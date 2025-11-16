import 'package:flutter/material.dart';

import 'screens/beneficiaires_screen.dart';
import 'screens/virements_screen.dart';
import 'services/api_client.dart';

void main() {
  runApp(const AdriaBankApp());
}

class AdriaBankApp extends StatelessWidget {
  const AdriaBankApp({super.key});

  @override
  Widget build(BuildContext context) {
    final theme = ThemeData(
      colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xFF1976D2)),
      useMaterial3: true,
      inputDecorationTheme: const InputDecorationTheme(border: OutlineInputBorder()),
    );
    return MaterialApp(
      title: 'Adria Bank Mobile',
      theme: theme,
      home: const _HomeShell(),
    );
  }
}

class _HomeShell extends StatefulWidget {
  const _HomeShell();

  @override
  State<_HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<_HomeShell> {
  final ApiClient _apiClient = ApiClient();
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final pages = [
      BeneficiairesScreen(apiClient: _apiClient),
      VirementsScreen(apiClient: _apiClient),
    ];
    return Scaffold(
      appBar: AppBar(
        title: const Text('Adria Bank'),
        centerTitle: true,
      ),
      body: AnimatedSwitcher(
        duration: const Duration(milliseconds: 300),
        child: IndexedStack(index: _index, children: pages.map((p) => KeyedSubtree(key: ValueKey(p.runtimeType), child: p)).toList()),
      ),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (value) => setState(() => _index = value),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.people_alt_outlined), selectedIcon: Icon(Icons.people_alt), label: 'Bénéficiaires'),
          NavigationDestination(icon: Icon(Icons.swap_horiz_outlined), selectedIcon: Icon(Icons.swap_horiz), label: 'Virements'),
        ],
      ),
    );
  }
}
