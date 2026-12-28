import Foundation

/// Generates optically-balanced Unicode geometric block arrows
/// proportioned specifically for Huawei Band 8's 1.47" (194x368) AMOLED display.
enum ArrowArtEngine {

    private static let neoGeometricTemplates: [Maneuver: [String]] = [
        .straight: [
            "..◢◣..",
            ".◢■■◣.",
            "◢■■■■◣",
            "..■■..",
            "..■■..",
            "..■■.."
        ],
        .turnLeft: [
            "..◢■...",
            ".◢■■■■◣",
            ".◥■■■■■",
            "..◥■.■■",
            ".....■■",
            ".....■■"
        ],
        .turnRight: [
            "...■◣..",
            "◢■■■■◣.",
            "■■■■■◤.",
            "■■.■◤..",
            "■■.....",
            "■■....."
        ],
        .slightLeft: [
            "■■■■◣.",
            "■■■■..",
            "■■.■◣.",
            "◥...■■",
            "....■■",
            "....■■"
        ],
        .slightRight: [
            ".◢■■■■",
            "..■■■■",
            ".◢■.■■",
            "■■...◤",
            "■■....",
            "■■...."
        ],
        .sharpLeft: [
            "...◢■◣",
            "..◢■■■",
            "■◢■.■■",
            "■■..■■",
            "■■■.■■",
            "....■■"
        ],
        .sharpRight: [
            "◢■◣...",
            "■■■◣..",
            "■■.■◣■",
            "■■..■■",
            "■■.■■■",
            "■■...."
        ],
        .uTurnLeft: [
            "..◢■■◣.",
            ".◢■■■■◣",
            ".■■..■■",
            "■■■■.■■",
            "◥■■◤.■■",
            ".◥◤..■■"
        ],
        .uTurnRight: [
            ".◢■■◣..",
            "◢■■■■◣.",
            "■■..■■.",
            "■■.■■■■",
            "■■.◥■■◤",
            "■■..◥◤."
        ],
        .roundabout: [
            "..◢■◣..",
            ".◢◤.◥◣.",
            "◢◤...◥◣",
            "◥◣...◢◤",
            ".◥◣.◢◤.",
            "..◥■◤.."
        ],
        .keepLeft: [
            "◢■◣....",
            "■■■....",
            ".■■..▪.",
            "..■■.▪.",
            "...■■..",
            "...■■.."
        ],
        .keepRight: [
            "....◢■◣",
            "....■■■",
            ".▪..■■.",
            ".▪.■■..",
            "..■■...",
            "..■■..."
        ],
        .merge: [
            "..◢◣..",
            ".◢■■◣.",
            "..■■..",
            ".■..■.",
            "■....■",
            "■....■"
        ],
        .arrive: [
            "..◢■◣..",
            ".◢■■■◣.",
            ".■◤.◥■.",
            ".◥■■■◤.",
            "..◥■◤..",
            "..━━━.."
        ]
    ]

    private static let cyberBoldTemplates: [Maneuver: [String]] = [
        .straight: [
            "..██..",
            ".████.",
            "██████",
            "..██..",
            "..██..",
            "..██.."
        ],
        .turnLeft: [
            "..██...",
            ".██████",
            "███████",
            ".██..██",
            "..█..██",
            ".....██"
        ],
        .turnRight: [
            "...██..",
            "██████.",
            "███████",
            "██..██.",
            "██..█..",
            "██....."
        ],
        .slightLeft: [
            "█████.",
            "████..",
            "██.██.",
            "....██",
            "....██",
            "....██"
        ],
        .slightRight: [
            ".█████",
            "..████",
            ".██.██",
            "██....",
            "██....",
            "██...."
        ],
        .sharpLeft: [
            "...███",
            "..████",
            "█.█.██",
            "██..██",
            "███.██",
            "....██"
        ],
        .sharpRight: [
            "███...",
            "████..",
            "██.█.█",
            "██..██",
            "██.███",
            "██...."
        ],
        .uTurnLeft: [
            ".█████.",
            "███████",
            "██...██",
            "████.██",
            ".██..██",
            ".....██"
        ],
        .uTurnRight: [
            ".█████.",
            "███████",
            "██...██",
            "██.████",
            "██..██.",
            "██....."
        ],
        .roundabout: [
            "..███..",
            ".██.██.",
            "██...██",
            "██...██",
            ".██.██.",
            "..███.."
        ],
        .keepLeft: [
            "███...",
            "███...",
            ".██.▪.",
            "..██..",
            "..██..",
            "..██.."
        ],
        .keepRight: [
            "...███",
            "...███",
            ".▪.██.",
            "..██..",
            "..██..",
            "..██.."
        ],
        .merge: [
            "..██..",
            ".████.",
            "..██..",
            ".█..█.",
            "█....█",
            "█....█"
        ],
        .arrive: [
            ".████.",
            "██..██",
            "██..██",
            ".████.",
            "..██..",
            ".━━━━."
        ]
    ]

    static func renderArrow(
        maneuver: Maneuver,
        style: ArrowStyle,
        calibration: SpaceCalibration,
        distanceMeters: Int? = nil
    ) -> String {
        if style == .compactHud {
            let bar = buildProximityBar(distanceMeters: distanceMeters)
            return "┏━━━━━━━┓\n┃   \(maneuver.shortBadge)   ┃\n┗━━━━━━━┛\n\(bar)"
        }

        let grid: [String]
        switch style {
        case .neoGeometric:
            grid = neoGeometricTemplates[maneuver] ?? neoGeometricTemplates[.straight]!
        case .cyberBold:
            grid = cyberBoldTemplates[maneuver] ?? cyberBoldTemplates[.straight]!
        case .compactHud:
            grid = []
        }

        let space = calibration.character
        return grid.map { $0.replacingOccurrences(of: ".", with: space) }.joined(separator: "\n")
    }

    static func buildProximityBar(distanceMeters: Int?) -> String {
        let filled: Int
        switch distanceMeters {
        case nil: filled = 4
        case let m? where m <= 30: filled = 7
        case let m? where m <= 60: filled = 6
        case let m? where m <= 120: filled = 5
        case let m? where m <= 250: filled = 4
        case let m? where m <= 500: filled = 3
        case let m? where m <= 1000: filled = 2
        default: filled = 1
        }
        return String(repeating: "■", count: filled) + String(repeating: "□", count: 7 - filled)
    }

    static func formatNotificationBody(
        instruction: NavigationInstruction,
        settings: BandNavSettings
    ) -> String {
        let arrow = renderArrow(
            maneuver: instruction.maneuver,
            style: settings.arrowStyle,
            calibration: settings.spaceCalibration,
            distanceMeters: instruction.distanceMeters
        )

        let cleanStreet = String(instruction.streetName.trimmingCharacters(in: .whitespacesAndNewlines).prefix(36))
        let street = cleanStreet.isEmpty ? "Ikuti rute" : cleanStreet

        var lines = [arrow]
        if settings.showProgressBar && settings.arrowStyle != .compactHud {
            lines.append(buildProximityBar(distanceMeters: instruction.distanceMeters))
        }
        lines.append("")
        lines.append(street)
        if settings.showEta, let eta = instruction.etaText, !eta.isEmpty {
            lines.append("⏱ \(eta)")
        }
        return lines.joined(separator: "\n")
    }
}
