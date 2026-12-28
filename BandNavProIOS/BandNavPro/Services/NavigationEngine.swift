import CoreLocation
import Foundation
import MapKit

@MainActor
final class NavigationEngine: NSObject, ObservableObject, CLLocationManagerDelegate {
    @Published var userLocation: CLLocation?
    @Published var locationAuthStatus: CLAuthorizationStatus = .notDetermined
    @Published var searchResults: [MKMapItem] = []
    @Published var activeRoute: MKRoute?
    @Published var destinationName: String = ""
    @Published var isNavigating: Bool = false
    @Published var isSearching: Bool = false
    @Published var errorMessage: String?
    @Published var currentInstruction: NavigationInstruction?

    private let locationManager = CLLocationManager()
    private weak var store: BandNavStore?

    private var routeSteps: [MKRoute.Step] = []
    private var currentStepIndex: Int = 0
    private var lastDispatchedStepIndex: Int = -1
    private var lastMilestoneBucket: Int = -1
    private var lastDispatchDate: Date = .distantPast
    private var estimatedSpeedMps: Double = 11.1 // ~40 km/h default fallback

    override init() {
        super.init()
        locationManager.delegate = self
        locationManager.desiredAccuracy = kCLLocationAccuracyBestForNavigation
        locationManager.distanceFilter = 5
        locationManager.activityType = .automotiveNavigation
        locationAuthStatus = locationManager.authorizationStatus
    }

    func attachStore(_ store: BandNavStore) {
        self.store = store
    }

    func requestLocationPermission() {
        locationManager.requestAlwaysAuthorization()
        locationManager.startUpdatingLocation()
    }

    func searchDestination(query: String) {
        let trimmed = query.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else {
            searchResults = []
            return
        }
        isSearching = true
        errorMessage = nil

        let request = MKLocalSearch.Request()
        request.naturalLanguageQuery = trimmed
        if let loc = userLocation {
            request.region = MKCoordinateRegion(
                center: loc.coordinate,
                latitudinalMeters: 30_000,
                longitudinalMeters: 30_000
            )
        }

        MKLocalSearch(request: request).start { [weak self] response, error in
            Task { @MainActor in
                guard let self else { return }
                self.isSearching = false
                if let error {
                    self.errorMessage = "Pencarian gagal: \(error.localizedDescription)"
                    return
                }
                self.searchResults = response?.mapItems ?? []
            }
        }
    }

    func startNavigation(to destination: MKMapItem) {
        guard let origin = userLocation else {
            requestLocationPermission()
            errorMessage = "Menunggu sinyal GPS iPhone... Coba lagi sebentar."
            return
        }

        errorMessage = nil
        destinationName = destination.name ?? "Tujuan"
        searchResults = []

        let request = MKDirections.Request()
        request.source = MKMapItem(placemark: MKPlacemark(coordinate: origin.coordinate))
        request.destination = destination
        request.transportType = .automobile
        request.requestsAlternateRoutes = false

        MKDirections(request: request).calculate { [weak self] response, error in
            Task { @MainActor in
                guard let self else { return }
                if let error {
                    self.errorMessage = "Gagal menghitung rute: \(error.localizedDescription)"
                    return
                }
                guard let route = response?.routes.first else {
                    self.errorMessage = "Rute tidak ditemukan."
                    return
                }
                self.beginRoute(route)
            }
        }
    }

    func stopNavigation() {
        isNavigating = false
        activeRoute = nil
        routeSteps = []
        currentStepIndex = 0
        currentInstruction = nil
        locationManager.allowsBackgroundLocationUpdates = false
        locationManager.pausesLocationUpdatesAutomatically = true
    }

    private func beginRoute(_ route: MKRoute) {
        activeRoute = route
        routeSteps = route.steps.filter { !$0.instructions.isEmpty || $0.distance > 0 }
        currentStepIndex = routeSteps.count > 1 ? 1 : 0
        lastDispatchedStepIndex = -1
        lastMilestoneBucket = -1
        isNavigating = true

        if route.expectedTravelTime > 0 && route.distance > 0 {
            estimatedSpeedMps = max(4.0, route.distance / route.expectedTravelTime)
        }

        // Keep GPS alive while iPhone is locked in pocket
        if locationAuthStatus == .authorizedAlways || locationAuthStatus == .authorizedWhenInUse {
            locationManager.allowsBackgroundLocationUpdates = true
            locationManager.pausesLocationUpdatesAutomatically = false
            locationManager.showsBackgroundLocationIndicator = true
            locationManager.startUpdatingLocation()
        }

        if let loc = userLocation {
            evaluateProgress(from: loc)
        }
    }

    // MARK: - CLLocationManagerDelegate

    nonisolated func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        let status = manager.authorizationStatus
        Task { @MainActor in
            self.locationAuthStatus = status
            if status == .authorizedAlways || status == .authorizedWhenInUse {
                manager.startUpdatingLocation()
            }
        }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard let latest = locations.last else { return }
        Task { @MainActor in
            self.userLocation = latest
            if latest.speed > 2.5 {
                self.estimatedSpeedMps = (self.estimatedSpeedMps * 0.7) + (latest.speed * 0.3)
            }
            if self.isNavigating {
                self.evaluateProgress(from: latest)
            }
        }
    }

    // MARK: - Turn-by-Turn Tracking

    private func evaluateProgress(from location: CLLocation) {
        guard isNavigating, currentStepIndex < routeSteps.count else { return }

        let step = routeSteps[currentStepIndex]
        let stepTarget = stepEndLocation(step)
        let distanceToTurn = location.distance(from: stepTarget)

        // Auto-advance when passing within 25 m of maneuver point
        if distanceToTurn < 25 && currentStepIndex + 1 < routeSteps.count {
            currentStepIndex += 1
            evaluateProgress(from: location)
            return
        }

        // Remaining total distance & live ETA
        let remainingMeters = distanceToTurn + routeSteps.dropFirst(currentStepIndex + 1).reduce(0.0) { $0 + $1.distance }
        let remainingSeconds = remainingMeters / max(3.0, estimatedSpeedMps)
        let etaString = formatEta(remainingSeconds: remainingSeconds)

        let metersInt = Int(distanceToTurn.rounded())
        let isFinalStep = currentStepIndex == routeSteps.count - 1
        let parsedManeuver = isFinalStep && metersInt < 45
            ? Maneuver.arrive
            : detectManeuver(from: step.instructions)
        let exitNum = extractExitNumber(from: step.instructions)
        let isToll = step.instructions.lowercased().contains("tol") || step.instructions.lowercased().contains("toll")

        let street = cleanStreet(step.instructions, fallback: destinationName)
        let instruction = NavigationInstruction(
            distanceText: formatDistance(meters: metersInt),
            distanceMeters: metersInt,
            maneuver: parsedManeuver,
            streetName: street,
            exitNumber: exitNum,
            etaText: etaString,
            isTollOrHighway: isToll
        )

        currentInstruction = instruction

        guard let settings = store?.settings else { return }
        let bucket = milestoneBucket(meters: metersInt, ecoToll: settings.ecoTollMode, isToll: isToll)
        let now = Date()

        let stepChanged = currentStepIndex != lastDispatchedStepIndex
        let milestoneChanged = bucket != lastMilestoneBucket && now.timeIntervalSince(lastDispatchDate) >= 2.5

        if stepChanged || milestoneChanged {
            BandNotificationManager.shared.dispatch(instruction: instruction, settings: settings)
            lastDispatchedStepIndex = currentStepIndex
            lastMilestoneBucket = bucket
            lastDispatchDate = now
        }

        if isFinalStep && metersInt < 20 {
            stopNavigation()
        }
    }

    private func stepEndLocation(_ step: MKRoute.Step) -> CLLocation {
        let count = step.polyline.pointCount
        if count > 0 {
            let coord = step.polyline.points()[count - 1].coordinate
            return CLLocation(latitude: coord.latitude, longitude: coord.longitude)
        }
        return CLLocation(latitude: step.polyline.coordinate.latitude, longitude: step.polyline.coordinate.longitude)
    }

    private func milestoneBucket(meters: Int, ecoToll: Bool, isToll: Bool) -> Int {
        if ecoToll && isToll && meters > 1500 {
            return 100 + (meters / 2000)
        }
        switch meters {
        case ...30: return 1
        case ...60: return 2
        case ...110: return 3
        case ...220: return 4
        case ...350: return 5
        case ...550: return 6
        case ...1100: return 7
        default: return 8
        }
    }

    private func formatDistance(meters: Int) -> String {
        if meters >= 1000 {
            let km = Double(meters) / 1000.0
            return String(format: "%.1f km", km).replacingOccurrences(of: ".", with: ",")
        }
        let rounded = max(10, (meters / 10) * 10)
        return "\(rounded) m"
    }

    private func formatEta(remainingSeconds: Double) -> String {
        let totalMinutes = max(1, Int((remainingSeconds / 60.0).rounded()))
        let duration: String
        if totalMinutes >= 60 {
            let h = totalMinutes / 60
            let m = totalMinutes % 60
            duration = m > 0 ? "\(h) jam \(m) mnt" : "\(h) jam"
        } else {
            duration = "\(totalMinutes) mnt"
        }
        let arrivalDate = Date().addingTimeInterval(remainingSeconds)
        let formatter = DateFormatter()
        formatter.dateFormat = "HH.mm"
        return "\(duration) · \(formatter.string(from: arrivalDate))"
    }

    private func detectManeuver(from raw: String) -> Maneuver {
        let lower = raw.lowercased()
        if lower.contains("tiba") || lower.contains("arrive") || lower.contains("destination") { return .arrive }
        if lower.contains("bundaran") || lower.contains("roundabout") { return .roundabout }
        if lower.contains("putar balik") || lower.contains("u-turn") {
            return (lower.contains("kanan") || lower.contains("right")) ? .uTurnRight : .uTurnLeft
        }
        if lower.contains("tajam kiri") || lower.contains("sharp left") { return .sharpLeft }
        if lower.contains("tajam kanan") || lower.contains("sharp right") { return .sharpRight }
        if lower.contains("serong kiri") || lower.contains("slight left") || lower.contains("bear left") { return .slightLeft }
        if lower.contains("serong kanan") || lower.contains("slight right") || lower.contains("bear right") { return .slightRight }
        if lower.contains("tetap di kiri") || lower.contains("keep left") { return .keepLeft }
        if lower.contains("tetap di kanan") || lower.contains("keep right") { return .keepRight }
        if lower.contains("gabung") || lower.contains("merge") { return .merge }
        if lower.contains("kiri") || lower.contains("left") { return .turnLeft }
        if lower.contains("kanan") || lower.contains("right") { return .turnRight }
        return .straight
    }

    private func extractExitNumber(from raw: String) -> Int? {
        let pattern = #"(?:keluar(?:an)?\s*(?:ke[- ]?)?|exit\s*(?:no\.?\s*)?)(\d+)"#
        guard let regex = try? NSRegularExpression(pattern: pattern, options: .caseInsensitive),
              let match = regex.firstMatch(in: raw, range: NSRange(raw.startIndex..., in: raw)),
              let range = Range(match.range(at: 1), in: raw) else {
            return nil
        }
        return Int(raw[range])
    }

    private func cleanStreet(_ instructions: String, fallback: String) -> String {
        let trimmed = instructions.trimmingCharacters(in: .whitespacesAndNewlines)
        return trimmed.isEmpty ? fallback : trimmed
    }
}
