import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:share_plus/share_plus.dart';
import 'package:url_launcher/url_launcher.dart';
import 'api.dart';
import 'theme.dart';

void main() => runApp(const GitRateApp());

class GitRateApp extends StatelessWidget {
  const GitRateApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'GitRate',
      debugShowCheckedModeBanner: false,
      theme: buildGitRateTheme(),
      home: const MainShell(),
    );
  }
}

class MainShell extends StatefulWidget {
  const MainShell({super.key});

  @override
  State<MainShell> createState() => _MainShellState();
}

class _MainShellState extends State<MainShell> {
  int _tab = 0;

  @override
  Widget build(BuildContext context) {
    final screens = [
      const ExplorerScreen(),
      const BrowseScreen(),
      const LeaderboardScreen(),
      const CompareScreen(),
    ];
    return Scaffold(
      body: screens[_tab],
      bottomNavigationBar: Container(
        decoration: const BoxDecoration(border: Border(top: BorderSide(color: GitRateColors.line))),
        child: NavigationBar(
          selectedIndex: _tab,
          onDestinationSelected: (i) => setState(() => _tab = i),
          destinations: const [
            NavigationDestination(icon: Icon(Icons.star_outline), selectedIcon: Icon(Icons.star, color: GitRateColors.accent), label: 'Explorer'),
            NavigationDestination(icon: Icon(Icons.grid_view_outlined), selectedIcon: Icon(Icons.grid_view, color: GitRateColors.accent), label: 'Browse'),
            NavigationDestination(icon: Icon(Icons.leaderboard_outlined), selectedIcon: Icon(Icons.leaderboard, color: GitRateColors.accent), label: 'Leaderboard'),
            NavigationDestination(icon: Icon(Icons.compare_arrows), selectedIcon: Icon(Icons.compare_arrows, color: GitRateColors.accent), label: 'Compare'),
          ],
        ),
      ),
    );
  }
}

class ExplorerScreen extends StatefulWidget {
  const ExplorerScreen({super.key});

  @override
  State<ExplorerScreen> createState() => _ExplorerScreenState();
}

class _ExplorerScreenState extends State<ExplorerScreen> {
  List<Map<String, dynamic>> _repos = [];
  String _query = '';
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final data = await GitRateApi.fetchIndex();
      if (mounted) setState(() { _repos = data; _loading = false; });
    } catch (_) {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final filtered = _repos.where((r) => (r['repo'] as String).toLowerCase().contains(_query.toLowerCase())).toList();
    return Scaffold(
      appBar: AppBar(title: const Text('gitrate', style: TextStyle(fontWeight: FontWeight.w600))),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: TextField(
              onChanged: (v) => setState(() => _query = v),
              decoration: InputDecoration(
                hintText: 'Filter owner/repo...',
                filled: true,
                fillColor: GitRateColors.surface2,
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(8), borderSide: const BorderSide(color: GitRateColors.line)),
                enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(8), borderSide: const BorderSide(color: GitRateColors.line)),
              ),
            ),
          ),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator(color: GitRateColors.accent))
                : RefreshIndicator(
                    onRefresh: _load,
                    child: filtered.isEmpty
                        ? const Center(child: Text('No rated repositories yet.', style: TextStyle(color: GitRateColors.muted)))
                        : ListView.separated(
                            padding: const EdgeInsets.symmetric(horizontal: 16),
                            itemCount: filtered.length,
                            separatorBuilder: (_, __) => const SizedBox(height: 10),
                            itemBuilder: (_, i) {
                              final r = filtered[i];
                              return ListTile(
                                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8), side: const BorderSide(color: GitRateColors.line)),
                                tileColor: GitRateColors.surface,
                                title: Text(r['repo'], style: const TextStyle(fontWeight: FontWeight.w500)),
                                subtitle: Text('${r['reviewCount']} review(s)', style: const TextStyle(color: GitRateColors.muted)),
                                trailing: Text('★ ${r['averageRating']}', style: const TextStyle(color: GitRateColors.accent, fontWeight: FontWeight.w600)),
                                onTap: () => Navigator.push(context, MaterialPageRoute(builder: (_) => RepoDetailScreen(repo: r['repo']))),
                              );
                            },
                          ),
                  ),
          ),
        ],
      ),
    );
  }
}

class BrowseScreen extends StatefulWidget {
  const BrowseScreen({super.key});

  @override
  State<BrowseScreen> createState() => _BrowseScreenState();
}

class _BrowseScreenState extends State<BrowseScreen> {
  List<Map<String, dynamic>> _apps = [];
  String _query = '';
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    GitRateApi.fetchCatalog().then((data) {
      if (mounted) setState(() { _apps = data; _loading = false; });
    });
  }

  @override
  Widget build(BuildContext context) {
    final filtered = _apps.where((a) {
      final q = _query.toLowerCase();
      return (a['name'] ?? '').toString().toLowerCase().contains(q) || (a['repo'] ?? '').toString().toLowerCase().contains(q);
    }).take(60).toList();

    return Scaffold(
      appBar: AppBar(title: const Text('Browse Catalog')),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: TextField(
              onChanged: (v) => setState(() => _query = v),
              decoration: InputDecoration(
                hintText: 'Search F-Droid & GitHub apps...',
                filled: true,
                fillColor: GitRateColors.surface2,
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(8), borderSide: const BorderSide(color: GitRateColors.line)),
                enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(8), borderSide: const BorderSide(color: GitRateColors.line)),
              ),
            ),
          ),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator(color: GitRateColors.accent))
                : ListView.separated(
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    itemCount: filtered.length,
                    separatorBuilder: (_, __) => const SizedBox(height: 10),
                    itemBuilder: (_, i) {
                      final a = filtered[i];
                      return ListTile(
                        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8), side: const BorderSide(color: GitRateColors.line)),
                        tileColor: GitRateColors.surface,
                        title: Text(a['name'] ?? a['repo']),
                        subtitle: Text(a['summary'] ?? a['repo'], maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(color: GitRateColors.muted)),
                        trailing: const Icon(Icons.chevron_right, color: GitRateColors.muted),
                        onTap: () => Navigator.push(context, MaterialPageRoute(builder: (_) => RepoDetailScreen(repo: a['repo']))),
                      );
                    },
                  ),
          ),
        ],
      ),
    );
  }
}

class RepoDetailScreen extends StatefulWidget {
  final String repo;
  const RepoDetailScreen({super.key, required this.repo});

  @override
  State<RepoDetailScreen> createState() => _RepoDetailScreenState();
}

class _RepoDetailScreenState extends State<RepoDetailScreen> {
  Map<String, dynamic>? _revData;
  Map<String, dynamic>? _ghData;
  Map<String, dynamic>? _relData;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final results = await Future.wait([
      GitRateApi.fetchRepoReviews(widget.repo),
      GitRateApi.fetchGitHubRepo(widget.repo),
      GitRateApi.fetchLatestRelease(widget.repo),
    ]);
    if (mounted) {
      setState(() {
        _revData = results[0];
        _ghData = results[1];
        _relData = results[2];
        _loading = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final reviews = List<Map<String, dynamic>>.from(_revData?['reviews'] ?? []);
    return Scaffold(
      appBar: AppBar(
        title: Text(widget.repo, style: const TextStyle(fontSize: 16)),
        actions: [
          IconButton(
            icon: const Icon(Icons.share),
            onPressed: () => Share.share('https://gitrate.pages.dev/repo.html?r=${Uri.encodeComponent(widget.repo)}'),
          ),
        ],
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator(color: GitRateColors.accent))
          : ListView(
              padding: const EdgeInsets.all(16),
              children: [
                if (_ghData != null)
                  Container(
                    padding: const EdgeInsets.all(14),
                    margin: const EdgeInsets.only(bottom: 16),
                    decoration: BoxDecoration(color: GitRateColors.surface, border: Border.all(color: GitRateColors.line), borderRadius: BorderRadius.circular(8)),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(_ghData!['description'] ?? 'No description', style: const TextStyle(fontSize: 14)),
                        const SizedBox(height: 8),
                        Text(
                          '★ ${_ghData!['stargazers_count']} STARS${_relData?['tag_name'] != null ? ' · LATEST: ${_relData!['tag_name']}' : ''}',
                          style: const TextStyle(color: GitRateColors.accent, fontSize: 12, fontWeight: FontWeight.w600),
                        ),
                      ],
                    ),
                  ),
                Row(
                  children: [
                    Expanded(
                      child: OutlinedButton(
                        style: OutlinedButton.styleFrom(side: const BorderSide(color: GitRateColors.accent), foregroundColor: GitRateColors.accent),
                        onPressed: () => launchUrl(Uri.parse(GitRateApi.rateUrl(widget.repo)), mode: LaunchMode.externalApplication),
                        child: const Text('Rate this repo'),
                      ),
                    ),
                    const SizedBox(width: 10),
                    OutlinedButton(
                      style: OutlinedButton.styleFrom(side: const BorderSide(color: GitRateColors.line), foregroundColor: GitRateColors.muted),
                      onPressed: () {
                        final badge = '[![GitRate](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/${GitRateApi.dbRepo}/main/badges/${widget.repo}.json&labelColor=0A0B0D&color=D4FF3A&style=flat-square)](https://gitrate.pages.dev/repo.html?r=${Uri.encodeComponent(widget.repo)})';
                        Clipboard.setData(ClipboardData(text: badge));
                        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Badge Markdown copied!')));
                      },
                      child: const Text('Copy badge'),
                    ),
                  ],
                ),
                const SizedBox(height: 20),
                if (reviews.isEmpty)
                  const Text('No written reviews yet. Be the first to rate it.', style: TextStyle(color: GitRateColors.muted))
                else
                  ...reviews.map((rev) => Container(
                        padding: const EdgeInsets.all(14),
                        margin: const EdgeInsets.only(bottom: 12),
                        decoration: BoxDecoration(color: GitRateColors.surface, border: Border.all(color: GitRateColors.line), borderRadius: BorderRadius.circular(8)),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Row(
                              mainAxisAlignment: MainAxisAlignment.spaceBetween,
                              children: [
                                Text('@${rev['author']}${rev['version'] != null ? ' · ${rev['version']}' : ''}', style: const TextStyle(color: GitRateColors.accent, fontSize: 13)),
                                Text('★ ${rev['rating']}/5', style: const TextStyle(color: GitRateColors.accent, fontWeight: FontWeight.w600)),
                              ],
                            ),
                            const SizedBox(height: 6),
                            Text(rev['title'] ?? '', style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 16)),
                            const SizedBox(height: 4),
                            Text(rev['body'] ?? '', style: const TextStyle(color: GitRateColors.muted)),
                          ],
                        ),
                      )),
              ],
            ),
    );
  }
}

class LeaderboardScreen extends StatelessWidget {
  const LeaderboardScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Leaderboard')),
      body: FutureBuilder<List<Map<String, dynamic>>>(
        future: GitRateApi.fetchIndex(),
        builder: (context, snap) {
          if (!snap.hasData) return const Center(child: CircularProgressIndicator(color: GitRateColors.accent));
          final repos = snap.data!;
          return ListView.separated(
            padding: const EdgeInsets.all(16),
            itemCount: repos.length,
            separatorBuilder: (_, __) => const SizedBox(height: 10),
            itemBuilder: (_, i) {
              final r = repos[i];
              return ListTile(
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8), side: const BorderSide(color: GitRateColors.line)),
                tileColor: GitRateColors.surface,
                leading: Text('#${i + 1}', style: const TextStyle(color: GitRateColors.muted, fontWeight: FontWeight.w600)),
                title: Text(r['repo']),
                trailing: Text('★ ${r['averageRating']} (${r['reviewCount']})', style: const TextStyle(color: GitRateColors.accent)),
                onTap: () => Navigator.push(context, MaterialPageRoute(builder: (_) => RepoDetailScreen(repo: r['repo']))),
              );
            },
          );
        },
      ),
    );
  }
}

class CompareScreen extends StatefulWidget {
  const CompareScreen({super.key});

  @override
  State<CompareScreen> createState() => _CompareScreenState();
}

class _CompareScreenState extends State<CompareScreen> {
  final _ctrlA = TextEditingController();
  final _ctrlB = TextEditingController();
  Map<String, dynamic>? _a;
  Map<String, dynamic>? _b;
  bool _loading = false;

  Future<void> _compare() async {
    setState(() => _loading = true);
    final res = await Future.wait([
      GitRateApi.fetchRepoReviews(_ctrlA.text.trim()),
      GitRateApi.fetchRepoReviews(_ctrlB.text.trim()),
    ]);
    if (mounted) setState(() { _a = res[0]; _b = res[1]; _loading = false; });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Compare Repos')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            TextField(controller: _ctrlA, decoration: const InputDecoration(hintText: 'First repo (owner/repo)')),
            const SizedBox(height: 10),
            TextField(controller: _ctrlB, decoration: const InputDecoration(hintText: 'Second repo (owner/repo)')),
            const SizedBox(height: 14),
            SizedBox(
              width: double.infinity,
              child: OutlinedButton(
                style: OutlinedButton.styleFrom(side: const BorderSide(color: GitRateColors.accent), foregroundColor: GitRateColors.accent),
                onPressed: _compare,
                child: const Text('Compare'),
              ),
            ),
            const SizedBox(height: 20),
            if (_loading) const CircularProgressIndicator(color: GitRateColors.accent),
            if (!_loading && (_a != null || _b != null))
              Row(
                children: [
                  Expanded(child: _card(_ctrlA.text.trim(), _a)),
                  const SizedBox(width: 12),
                  Expanded(child: _card(_ctrlB.text.trim(), _b)),
                ],
              ),
          ],
        ),
      ),
    );
  }

  Widget _card(String name, Map<String, dynamic>? data) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(color: GitRateColors.surface, border: Border.all(color: GitRateColors.line), borderRadius: BorderRadius.circular(8)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(name, style: const TextStyle(fontWeight: FontWeight.w600)),
          const SizedBox(height: 8),
          Text(data != null ? '★ ${data['averageRating']}/5 (${data['reviewCount']})' : 'No reviews', style: const TextStyle(color: GitRateColors.accent)),
        ],
      ),
    );
  }
}
