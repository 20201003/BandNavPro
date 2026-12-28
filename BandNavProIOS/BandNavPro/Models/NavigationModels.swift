import Foundation

enum Maneuver: String, CaseIterable, Identifiable, Codable {
    case straight = "STRAIGHT"
    case turnLeft = "TURN_LEFT"
    case turnRight = "TURN_RIGHT"
    case slightLeft = "SLIGHT_LEFT"
    case slightRight = "SLIGHT_RIGHT"
    case sharpLeft = "SHARP_LEFT"
    case sharpRight = "SHARP_RIGHT"
    case uTurnLeft = "U_TURN_LEFT"
    case uTurnRight = "U_TURN_RIGHT"
    case roundabout = "ROUNDABOUT"
    case keepLeft = "KEEP_LEFT"
    case keepRight = "KEEP_RIGHT"
    case merge = "MERGE"
    case arrive = "ARRIVE"

    var id: String { rawValue }

    var labelId: String {
        switch self {
        case .straight: return "LURUS"
        case .turnLeft: return "KIRI"
        case .turnRight: return "KANAN"
        case .slightLeft: return "SERONG KIRI"
        case .slightRight: return "SERONG KANAN"
        case .sharpLeft: return "TAJAM KIRI"
        case .sharpRight: return "TAJAM KANAN"
        case .uTurnLeft: return "PUTAR BALIK"
        case .uTurnRight: return "PUTAR KANAN"
        case .roundabout: return "BUNDARAN"
        case .keepLeft: return "TETAP KIRI"
        case .keepRight: return "TETAP KANAN"
        case .merge: return "GABUNG"
        case .arrive: return "TIBA"
        }
    }

    var shortBadge: String {
        switch self {
        case .straight: return "↑"
        case .turnLeft: return "←"
        case .turnRight: return "→"
        case .slightLeft: return "↖"
        case .slightRight: return "↗"
        case .sharpLeft: return "↙"
        case .sharpRight: return "↘"
        case .uTurnLeft: return "↶"
        case .uTurnRight: return "↷"
        case .roundabout: return "↻"
        case .keepLeft: return "↰"
        case .keepRight: return "↱"
        case .merge: return "⑂"
        case .arrive: return "◎"
        }
    }
}

enum ArrowStyle: String, CaseIterable, Identifiable, Codable {
    case neoGeometric = "NEO_GEOMETRIC"
    case cyberBold = "CYBER_BOLD"
    case compactHud = "COMPACT_HUD"

    var id: String { rawValue }

    var displayName: String {
        switch self {
        case .neoGeometric: return "Neo-Geometric Pro"
        case .cyberBold: return "Cyber Pixel Bold"
        case .compactHud: return "Compact Minimal"
        }
    }

    var subtitle: String {
        switch self {
        case .neoGeometric: return "Panah blok bevel 45° tajam & proporsional"
        case .cyberBold: return "Blok tebal kontras tinggi untuk siang hari"
        case .compactHud: return "Ikon ringkas + bar jarak cepat dibaca"
        }
    }
}

enum SpaceCalibration: String, CaseIterable, Identifiable, Codable {
    case brailleBlank = "BRAILLE_BLANK"
    case emSpace = "EM_SPACE"
    case ideographic = "IDEOGRAPHIC"
    case microDot = "MICRO_DOT"

    var id: String { rawValue }

    var displayName: String {
        switch self {
        case .brailleBlank: return "Braille Blank (Default)"
        case .emSpace: return "Em Space"
        case .ideographic: return "Full-Width Space"
        case .microDot: return "Subtle Dot Grid"
        }
    }

    var character: String {
        switch self {
        case .brailleBlank: return "\u{2800}"
        case .emSpace: return "\u{2003}"
        case .ideographic: return "\u{3000}"
        case .microDot: return "·"
        }
    }
}

struct NavigationInstruction: Identifiable, Equatable {
    let id = UUID()
    let distanceText: String
    let distanceMeters: Int?
    let maneuver: Maneuver
    let streetName: String
    let exitNumber: Int?
    let etaText: String?
    let isTollOrHighway: Bool

    init(
        distanceText: String,
        distanceMeters: Int?,
        maneuver: Maneuver,
        streetName: String,
        exitNumber: Int? = nil,
        etaText: String? = nil,
        isTollOrHighway: Bool = false
    ) {
        self.distanceText = distanceText
        self.distanceMeters = distanceMeters
        self.maneuver = maneuver
        self.streetName = streetName
        self.exitNumber = exitNumber
        self.etaText = etaText
        self.isTollOrHighway = isTollOrHighway
    }

    var headerLine: String {
        let action: String
        if maneuver == .roundabout, let exitNumber {
            action = "EXIT \(exitNumber)"
        } else {
            action = maneuver.labelId
        }
        return distanceText.isEmpty ? action : "\(distanceText) · \(action)"
    }
}

struct BandNavSettings: Codable, Equatable {
    var arrowStyle: ArrowStyle = .neoGeometric
    var spaceCalibration: SpaceCalibration = .brailleBlank
    var doubleVibrateNearTurn: Bool = true
    var ecoTollMode: Bool = true
    var showProgressBar: Bool = false
    var showEta: Bool = true
}
