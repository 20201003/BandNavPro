import MapKit
import SwiftUI

private let demoScenarios: [NavigationInstruction] = [
    NavigationInstruction(distanceText: "200 m", distanceMeters: 200, maneuver: .turnLeft, streetName: "Jl. Jend. Sudirman", etaText: "12 mnt · 08.05"),
    NavigationInstruction(distanceText: "150 m", distanceMeters: 150, maneuver: .turnRight, streetName: "Jl. MH Thamrin", etaText: "10 mnt · 08.03"),
    NavigationInstruction(distanceText: "300 m", distanceMeters: 300, maneuver: .roundabout, streetName: "Jl. Merdeka", exitNumber: 2, etaText: "8 mnt · 08.01"),
    NavigationInstruction(distanceText: "50 m", distanceMeters: 50, maneuver: .uTurnLeft, streetName: "Jl. Sudirman", etaText: "6 mnt · 07.59"),
    NavigationInstruction(distanceText: "500 m", distanceMeters: 500, maneuver: .straight, streetName: "Jl. Gatot Subroto", etaText: "15 mnt · 08.08"),
    NavigationInstruction(distanceText: "120 m", distanceMeters: 120, maneuver: .slightLeft, streetName: "Jl. Rasuna Said", etaText: "9 mnt · 08.02"),
    NavigationInstruction(distanceText: "120 m", distanceMeters: 120, maneuver: .slightRight, streetName: "Jl. Asia Afrika", etaText: "7 mnt · 08.00"),
    NavigationInstruction(distanceText: "80 m", distanceMeters: 80, maneuver: .sharpLeft, streetName: "Jl. Raya Dungus", etaText: "5 mnt · 07.58"),
    NavigationInstruction(distanceText: "400 m", distanceMeters: 400, maneuver: .keepRight, streetName: "Tol Dalam Kota", etaText: "22 mnt · 08.15", isTollOrHighway: true),
    NavigationInstruction(distanceText: "100 m", distanceMeters: 100, maneuver: .merge, streetName: "Gerbang Tol Semanggi", etaText: "18 mnt · 08.11", isTollOrHighway: true),
    NavigationInstruction(distanceText: "20 m", distanceMeters: 20, maneuver: .arrive, streetName: "Tujuan di Kiri", etaText: "1 mnt · 07.54")
]

struct ContentView: View {
    @EnvironmentObject private var store: BandNavStore
    @EnvironmentObject private var navEngine: NavigationEngine

    private let electricLime = Color(red: 0.776, green: 1.0, blue: 0.0)

    var body: some View {
        TabView {
            NavigationTabView()
                .tabItem {
                    Label("Navigasi", systemImage: "location.north.fill")
                }

            PreviewAndSettingsTabView()
                .tabItem {
                    Label("Band 8 & Setting", systemImage: "applewatch")
                }
        }
        .tint(electricLime)
    }
}

// MARK: - Tab 1: Live Turn-by-Turn MapKit Navigation

struct NavigationTabView: View {
    @EnvironmentObject private var store: BandNavStore
    @EnvironmentObject private var navEngine: NavigationEngine

    @State private var searchText: String = ""
    @State private var cameraPosition: MapCameraPosition = .userLocation(fallback: .automatic)

    private let obsidianBg = Color(red: 0.027, green: 0.039, blue: 0.059)
    private let cardSurface = Color(red: 0.067, green: 0.090, blue: 0.133)
    private let electricLime = Color(red: 0.776, green: 1.0, blue: 0.0)
    private let hudCyan = Color(red: 0.0, green: 0.898, blue: 1.0)

    var body: some View {
        ZStack(alignment: .top) {
            Map(position: $cameraPosition) {
                UserAnnotation()
                if let route = navEngine.activeRoute {
                    MapPolyline(route.polyline)
                        .stroke(electricLime, lineWidth: 5)
                }
            }
            .mapStyle(.standard(elevation: .realistic))
            .ignoresSafeArea(edges: .top)

            VStack(spacing: 12) {
                // Search Bar
                HStack(spacing: 10) {
                    Image(systemName: "magnifyingglass")
                        .foregroundStyle(hudCyan)
                    TextField("Cari tujuan (mis. Monas, Stasiun Gambir)...", text: $searchText)
                        .textInputAutocapitalization(.words)
                        .submitLabel(.search)
                        .onSubmit {
                            navEngine.searchDestination(query: searchText)
                        }
                    if !searchText.isEmpty {
                        Button {
                            searchText = ""
                            navEngine.searchResults = []
                        } label: {
                            Image(systemName: "xmark.circle.fill")
                                .foregroundStyle(.secondary)
                        }
                    }
                }
                .padding(14)
                .background(cardSurface.opacity(0.95))
                .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(Color.white.opacity(0.12), lineWidth: 1)
                )

                // Location Permission Banner if needed
                if navEngine.locationAuthStatus == .notDetermined || navEngine.locationAuthStatus == .denied {
                    Button {
                        navEngine.requestLocationPermission()
                    } label: {
                        HStack {
                            Image(systemName: "location.slash.fill")
                                .foregroundStyle(.orange)
                            Text("Aktifkan Izin GPS (Selalu / Always) agar jalan di saku")
                                .font(.caption.bold())
                                .foregroundStyle(.white)
                            Spacer()
                            Text("Izinkan")
                                .font(.caption.bold())
                                .foregroundStyle(.black)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 5)
                                .background(electricLime)
                                .clipShape(Capsule())
                        }
                        .padding(12)
                        .background(cardSurface.opacity(0.95))
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                    }
                }

                if let error = navEngine.errorMessage {
                    Text(error)
                        .font(.caption)
                        .foregroundStyle(.orange)
                        .padding(10)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(cardSurface.opacity(0.95))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }

                // Search Results Dropdown
                if !navEngine.searchResults.isEmpty {
                    ScrollView {
                        VStack(spacing: 0) {
                            ForEach(navEngine.searchResults.prefix(6), id: \.self) { item in
                                Button {
                                    navEngine.startNavigation(to: item)
                                } label: {
                                    HStack {
                                        VStack(alignment: .leading, spacing: 2) {
                                            Text(item.name ?? "Lokasi")
                                                .font(.subheadline.bold())
                                                .foregroundStyle(.white)
                                            Text(item.placemark.title ?? "")
                                                .font(.caption)
                                                .foregroundStyle(.secondary)
                                                .lineLimit(1)
                                        }
                                        Spacer()
                                        Image(systemName: "arrow.triangle.turn.up.right.diamond.fill")
                                            .foregroundStyle(electricLime)
                                    }
                                    .padding(12)
                                }
                                Divider().overlay(Color.white.opacity(0.08))
                            }
                        }
                    }
                    .frame(maxHeight: 240)
                    .background(cardSurface.opacity(0.96))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                }

                Spacer()

                // Active Navigation HUD Card
                if navEngine.isNavigating, let live = navEngine.currentInstruction {
                    VStack(spacing: 12) {
                        HStack {
                            VStack(alignment: .leading, spacing: 4) {
                                Text(live.headerLine)
                                    .font(.title3.bold())
                                    .foregroundStyle(.white)
                                Text(live.streetName)
                                    .font(.subheadline)
                                    .foregroundStyle(.secondary)
                                    .lineLimit(1)
                                if let eta = live.etaText {
                                    Text("⏱ \(eta) · Terkirim ke Huawei Band 8")
                                        .font(.caption.bold())
                                        .foregroundStyle(hudCyan)
                                }
                            }
                            Spacer()
                            Text(live.maneuver.shortBadge)
                                .font(.system(size: 34, weight: .black))
                                .foregroundStyle(electricLime)
                        }

                        Button(role: .destructive) {
                            navEngine.stopNavigation()
                        } label: {
                            Text("Hentikan Navigasi")
                                .font(.subheadline.bold())
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 12)
                                .background(Color.red.opacity(0.22))
                                .foregroundStyle(.red)
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                        }
                    }
                    .padding(16)
                    .background(obsidianBg.opacity(0.94))
                    .clipShape(RoundedRectangle(cornerRadius: 20))
                    .overlay(
                        RoundedRectangle(cornerRadius: 20)
                            .stroke(electricLime.opacity(0.45), lineWidth: 1)
                    )
                }
            }
            .padding()
        }
        .onAppear {
            navEngine.requestLocationPermission()
        }
    }
}

// MARK: - Tab 2: Live Huawei Band 8 Preview & Settings

struct PreviewAndSettingsTabView: View {
    @EnvironmentObject private var store: BandNavStore
    @State private var selectedDemoIndex: Int = 0
    @State private var toastText: String?

    private let obsidianBg = Color(red: 0.027, green: 0.039, blue: 0.059)
    private let cardSurface = Color(red: 0.067, green: 0.090, blue: 0.133)
    private let electricLime = Color(red: 0.776, green: 1.0, blue: 0.0)
    private let hudCyan = Color(red: 0.0, green: 0.898, blue: 1.0)

    var body: some View {
        let activeDemo = demoScenarios[selectedDemoIndex]

        ScrollView {
            VStack(spacing: 18) {
                // Header
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        HStack(spacing: 6) {
                            Text("BandNav")
                                .font(.title2.weight(.heavy))
                                .foregroundStyle(.white)
                            Text("PRO iOS")
                                .font(.caption2.weight(.black))
                                .foregroundStyle(.black)
                                .padding(.horizontal, 7)
                                .padding(.vertical, 3)
                                .background(electricLime)
                                .clipShape(RoundedRectangle(cornerRadius: 6))
                        }
                        Text("Huawei Band 8 · MapKit Turn-by-Turn")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                    Spacer()
                }

                // Live Preview Card
                VStack(spacing: 14) {
                    HStack {
                        Text("PREVIEW HUAWEI BAND 8")
                            .font(.caption2.bold())
                            .foregroundStyle(hudCyan)
                        Spacer()
                        Text(store.settings.arrowStyle.displayName)
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                    }

                    HuaweiBand8PreviewView(instruction: activeDemo, settings: store.settings)

                    // Maneuver Selector Pills
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(Array(demoScenarios.enumerated()), id: \.offset) { index, scenario in
                                let selected = index == selectedDemoIndex
                                Button {
                                    selectedDemoIndex = index
                                } label: {
                                    Text("\(scenario.maneuver.shortBadge) \(scenario.maneuver.labelId)")
                                        .font(.caption.bold())
                                        .padding(.horizontal, 12)
                                        .padding(.vertical, 8)
                                        .background(selected ? electricLime : Color.white.opacity(0.08))
                                        .foregroundStyle(selected ? .black : .white)
                                        .clipShape(Capsule())
                                }
                            }
                        }
                    }

                    // 1-Tap Test Notification Button
                    Button {
                        BandNotificationManager.shared.dispatch(
                            instruction: activeDemo,
                            settings: store.settings,
                            forceDoubleVibrate: store.settings.doubleVibrateNearTurn
                        )
                        toastText = "Notifikasi tes dikirim! Cek layar Huawei Band 8 kamu."
                        DispatchQueue.main.asyncAfter(deadline: .now() + 2.5) {
                            toastText = nil
                        }
                    } label: {
                        Label("Kirim Tes ke Huawei Band 8", systemImage: "paperplane.fill")
                            .font(.subheadline.weight(.heavy))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(electricLime)
                            .foregroundStyle(.black)
                            .clipShape(RoundedRectangle(cornerRadius: 14))
                    }

                    if let toastText {
                        Text(toastText)
                            .font(.caption.bold())
                            .foregroundStyle(electricLime)
                    }
                }
                .padding(18)
                .background(cardSurface)
                .clipShape(RoundedRectangle(cornerRadius: 24))
                .overlay(
                    RoundedRectangle(cornerRadius: 24)
                        .stroke(Color.white.opacity(0.08), lineWidth: 1)
                )

                // Arrow Style Card
                VStack(alignment: .leading, spacing: 10) {
                    Text("Gaya Panah & Kalibrasi Layar")
                        .font(.headline)
                        .foregroundStyle(.white)

                    ForEach(ArrowStyle.allCases) { style in
                        let selected = store.settings.arrowStyle == style
                        Button {
                            store.settings.arrowStyle = style
                        } label: {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(style.displayName)
                                        .font(.subheadline.bold())
                                        .foregroundStyle(selected ? electricLime : .white)
                                    Text(style.subtitle)
                                        .font(.caption)
                                        .foregroundStyle(.secondary)
                                }
                                Spacer()
                                if selected {
                                    Image(systemName: "checkmark.circle.fill")
                                        .foregroundStyle(electricLime)
                                }
                            }
                            .padding(12)
                            .background(selected ? electricLime.opacity(0.12) : Color.white.opacity(0.05))
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                        }
                    }

                    Text("Kalibrasi Spasi Font Band 8")
                        .font(.caption.bold())
                        .foregroundStyle(.secondary)
                        .padding(.top, 4)

                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(SpaceCalibration.allCases) { cal in
                                let selected = store.settings.spaceCalibration == cal
                                Button {
                                    store.settings.spaceCalibration = cal
                                } label: {
                                    Text(cal.displayName)
                                        .font(.caption.bold())
                                        .padding(.horizontal, 11)
                                        .padding(.vertical, 7)
                                        .background(selected ? hudCyan : Color.white.opacity(0.08))
                                        .foregroundStyle(selected ? .black : .white)
                                        .clipShape(Capsule())
                                }
                            }
                        }
                    }
                }
                .padding(16)
                .background(cardSurface)
                .clipShape(RoundedRectangle(cornerRadius: 20))

                // Feature Toggles Card
                VStack(alignment: .leading, spacing: 12) {
                    Text("Fitur Cerdas Berkendara")
                        .font(.headline)
                        .foregroundStyle(.white)

                    Toggle("Tampilkan ETA / Waktu Tiba", isOn: $store.settings.showEta)
                    Toggle("Getar 2x Dekat Belokan (≤ 100 m)", isOn: $store.settings.doubleVibrateNearTurn)
                    Toggle("Mode Hemat & Tol", isOn: $store.settings.ecoTollMode)
                    Toggle("Bar Jarak Visual HUD (■■■■□□□)", isOn: $store.settings.showProgressBar)
                }
                .tint(electricLime)
                .padding(16)
                .background(cardSurface)
                .clipShape(RoundedRectangle(cornerRadius: 20))

                // Huawei Health iOS Guide
                VStack(alignment: .leading, spacing: 6) {
                    Text("Tips Huawei Health iOS")
                        .font(.subheadline.bold())
                        .foregroundStyle(hudCyan)
                    Text("1. Buka Pengaturan iPhone → Bluetooth → ikon (i) Huawei Band 8 → aktifkan 'Bagikan Pemberitahuan Sistem'.\n2. Buka Huawei Health → Perangkat → Huawei Band 8 → Pemberitahuan → AKTIFKAN 'BandNav Pro' (atau 'Lainnya').\n3. Pilih izin Lokasi 'Selalu' agar navigasi tetap aktif saat iPhone di saku.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .lineSpacing(3)
                }
                .padding(14)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(cardSurface)
                .clipShape(RoundedRectangle(cornerRadius: 16))
            }
            .padding()
        }
        .background(obsidianBg.ignoresSafeArea())
    }
}
