import Foundation
import LichVietShared

struct IosReleaseInfo: Identifiable {
    let id = UUID()
    let versionName: String
    let tagName: String
    let changelog: String
    let releasePageURL: URL
}

enum IosUpdateCheckResult {
    case updateAvailable(IosReleaseInfo)
    case upToDate(String)
    case noReleasePublished
    case error(String)
}

enum IosUpdateChecker {
    private static let latestAPI = URL(string: "https://api.github.com/repos/iplam24/LichViet/releases/latest")!
    static let releasesPage = URL(string: "https://github.com/iplam24/LichViet/releases")!

    static func currentAppVersion() -> String {
        (Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String) ?? "1.0.0"
    }

    static func checkLatestRelease() async -> IosUpdateCheckResult {
        let current = currentAppVersion()
        var request = URLRequest(url: latestAPI)
        request.timeoutInterval = 10
        request.setValue("application/vnd.github+json", forHTTPHeaderField: "Accept")
        request.setValue("LichViet-iOS/\(current)", forHTTPHeaderField: "User-Agent")

        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            guard let http = response as? HTTPURLResponse else {
                return .error("Phản hồi mạng không hợp lệ.")
            }
            if http.statusCode == 404 {
                return .noReleasePublished
            }
            guard (200...299).contains(http.statusCode) else {
                return .error("GitHub trả về mã lỗi HTTP \(http.statusCode).")
            }
            guard let json = try JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let tagName = json["tag_name"] as? String, !tagName.isEmpty else {
                return .noReleasePublished
            }

            let remote = AppVersionComparator.shared.normalize(raw: tagName)
            if !AppVersionComparator.shared.isNewer(remoteVersion: remote, currentVersion: current) {
                return .upToDate(current)
            }

            let body = (json["body"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let htmlUrl = (json["html_url"] as? String).flatMap(URL.init(string:)) ?? releasesPage
            return .updateAvailable(
                IosReleaseInfo(
                    versionName: remote,
                    tagName: tagName,
                    changelog: body.isEmpty ? "Cải thiện hiệu năng và sửa lỗi trên Lịch Việt." : body,
                    releasePageURL: htmlUrl
                )
            )
        } catch {
            return .error(error.localizedDescription)
        }
    }
}
