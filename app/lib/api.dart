import 'dart:convert';
import 'package:http/http.dart' as http;

class GitRateApi {
  static const dbRepo = 'shreyagarwal72/foss-reviews-db';
  static const rawBase = 'https://raw.githubusercontent.com/$dbRepo/main';
  static const edgeBase = 'https://gitrate.pages.dev';

  static Future<List<Map<String, dynamic>>> fetchIndex() async {
    final res = await http.get(Uri.parse('$rawBase/index.json?t=${DateTime.now().millisecondsSinceEpoch}'));
    if (res.statusCode != 200) throw Exception('HTTP ${res.statusCode}');
    final data = jsonDecode(res.body) as Map<String, dynamic>;
    return List<Map<String, dynamic>>.from(data['repos'] ?? []);
  }

  static Future<List<Map<String, dynamic>>> fetchCatalog() async {
    final res = await http.get(Uri.parse('$rawBase/catalog.json?t=${DateTime.now().millisecondsSinceEpoch}'));
    if (res.statusCode != 200) return [];
    final data = jsonDecode(res.body) as Map<String, dynamic>;
    return List<Map<String, dynamic>>.from(data['apps'] ?? []);
  }

  static Future<Map<String, dynamic>?> fetchRepoReviews(String repo) async {
    final res = await http.get(Uri.parse('$rawBase/reviews/$repo.json?t=${DateTime.now().millisecondsSinceEpoch}'));
    if (res.statusCode != 200) return null;
    return jsonDecode(res.body) as Map<String, dynamic>;
  }

  static Future<Map<String, dynamic>?> fetchGitHubRepo(String repo) async {
    final res = await http.get(Uri.parse('$edgeBase/repos/$repo'));
    if (res.statusCode != 200) return null;
    return jsonDecode(res.body) as Map<String, dynamic>;
  }

  static Future<Map<String, dynamic>?> fetchLatestRelease(String repo) async {
    final res = await http.get(Uri.parse('$edgeBase/repos/$repo/releases/latest'));
    if (res.statusCode != 200) return null;
    return jsonDecode(res.body) as Map<String, dynamic>;
  }

  static String rateUrl(String repo) =>
      'https://github.com/$dbRepo/issues/new?template=submit-review.yml&title=${Uri.encodeComponent('[Review] $repo')}&repo=${Uri.encodeComponent(repo)}';
}
