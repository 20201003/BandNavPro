import SwiftUI

struct HuaweiBand8PreviewView: View {
    let instruction: NavigationInstruction
    let settings: BandNavSettings

    private let electricLime = Color(red: 0.776, green: 1.0, blue: 0.0)
    private let hudCyan = Color(red: 0.0, green: 0.898, blue: 1.0)
    private let notifOrange = Color(red: 1.0, green: 0.584, blue: 0.0)

    var body: some View {
        let arrowText = ArrowArtEngine.renderArrow(
            maneuver: instruction.maneuver,
            style: settings.arrowStyle,
            calibration: settings.spaceCalibration,
            distanceMeters: instruction.distanceMeters
        )

        VStack(spacing: 0) {
            // Top Strap
            UnevenRoundedRectangle(topLeadingRadius: 18, topTrailingRadius: 18)
                .fill(LinearGradient(colors: [Color(white: 0.09), Color(white: 0.16)], startPoint: .top, endPoint: .bottom))
                .frame(width: 104, height: 24)

            // Watch Body + Side Button
            HStack(spacing: 0) {
                Spacer().frame(width: 6)

                ZStack {
                    RoundedRectangle(cornerRadius: 34, style: .continuous)
                        .fill(
                            LinearGradient(
                                colors: [Color(white: 0.28), Color(white: 0.10), Color(white: 0.20)],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .shadow(color: hudCyan.opacity(0.22), radius: 18, y: 10)

                    // AMOLED Display
                    VStack(spacing: 8) {
                        ZStack {
                            Circle()
                                .fill(LinearGradient(colors: [Color.orange.opacity(0.85), notifOrange], startPoint: .topLeading, endPoint: .bottomTrailing))
                                .frame(width: 26, height: 26)
                            Image(systemName: "message.fill")
                                .font(.system(size: 12, weight: .bold))
                                .foregroundStyle(.white)
                        }

                        Text(instruction.headerLine)
                            .font(.system(size: 15, weight: .bold))
                            .foregroundStyle(.white)
                            .lineLimit(1)
                            .minimumScaleFactor(0.8)

                        Text(arrowText)
                            .font(.system(size: settings.arrowStyle == .compactHud ? 14 : 16, weight: .bold, design: .monospaced))
                            .foregroundStyle(.white)
                            .multilineTextAlignment(.center)
                            .lineSpacing(1)
                            .padding(.vertical, 4)

                        if settings.showProgressBar && settings.arrowStyle != .compactHud {
                            Text(ArrowArtEngine.buildProximityBar(distanceMeters: instruction.distanceMeters))
                                .font(.system(size: 11, weight: .bold, design: .monospaced))
                                .foregroundStyle(electricLime)
                        }

                        VStack(spacing: 3) {
                            Text(instruction.streetName)
                                .font(.system(size: 13, weight: .medium))
                                .foregroundStyle(Color(white: 0.90))
                                .multilineTextAlignment(.center)
                                .lineLimit(2)

                            if settings.showEta, let eta = instruction.etaText, !eta.isEmpty {
                                Text("⏱ \(eta)")
                                    .font(.system(size: 11, weight: .semibold))
                                    .foregroundStyle(hudCyan)
                                    .lineLimit(1)
                            }

                            Text("Baru saja")
                                .font(.system(size: 10))
                                .foregroundStyle(Color(white: 0.50))
                        }

                        Capsule()
                            .fill(Color(white: 0.30))
                            .frame(width: 34, height: 3)
                            .padding(.top, 4)
                    }
                    .padding(.horizontal, 14)
                    .padding(.vertical, 14)
                    .frame(maxWidth: .infinity)
                    .background(Color.black)
                    .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 28, style: .continuous)
                            .stroke(Color.white.opacity(0.09), lineWidth: 1)
                    )
                    .padding(6)
                }
                .frame(width: 192)

                // Hardware Side Button
                UnevenRoundedRectangle(bottomTrailingRadius: 4, topTrailingRadius: 4)
                    .fill(Color(white: 0.28))
                    .frame(width: 6, height: 38)
            }

            // Bottom Strap
            UnevenRoundedRectangle(bottomLeadingRadius: 18, bottomTrailingRadius: 18)
                .fill(LinearGradient(colors: [Color(white: 0.16), Color(white: 0.09)], startPoint: .top, endPoint: .bottom))
                .frame(width: 104, height: 24)
        }
    }
}
