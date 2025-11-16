import 'package:flutter/material.dart';

import '../models/beneficiaire.dart';
import '../services/api_client.dart';

class BeneficiairesScreen extends StatefulWidget {
  const BeneficiairesScreen({super.key, required this.apiClient});

  final ApiClient apiClient;

  @override
  State<BeneficiairesScreen> createState() => _BeneficiairesScreenState();
}

class _BeneficiairesScreenState extends State<BeneficiairesScreen> {
  final _nomController = TextEditingController();
  final _prenomController = TextEditingController();
  final _ribController = TextEditingController();
  BeneficiaireType _formType = BeneficiaireType.physique;
  BeneficiaireType? _filter;

  bool _loading = false;
  bool _saving = false;
  String? _error;
  List<Beneficiaire> _items = [];

  @override
  void initState() {
    super.initState();
    _fetchData();
  }

  Future<void> _fetchData() async {
    if (!mounted) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final beneficiaires = await widget.apiClient.fetchBeneficiaires(type: _filter);
      if (mounted) {
        setState(() => _items = beneficiaires);
      }
    } catch (e) {
      if (mounted) {
        setState(() => _error = e.toString());
      }
    } finally {
      if (mounted) {
        setState(() => _loading = false);
      }
    }
  }

  Future<void> _submit() async {
    if (_nomController.text.trim().isEmpty || _prenomController.text.trim().isEmpty || _ribController.text.trim().length < 10) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Merci de renseigner le formulaire.')));
      return;
    }
    if (!mounted) return;
    setState(() => _saving = true);
    try {
      await widget.apiClient.createBeneficiaire(
        BeneficiaireInput(
          nom: _nomController.text.trim(),
          prenom: _prenomController.text.trim(),
          rib: _ribController.text.trim(),
          type: _formType,
        ),
      );
      _nomController.clear();
      _prenomController.clear();
      _ribController.clear();
      _formType = BeneficiaireType.physique;
      await _fetchData();
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Bénéficiaire enregistré.')));
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Erreur: $e')));
      }
    } finally {
      if (mounted) {
        setState(() => _saving = false);
      }
    }
  }

  @override
  void dispose() {
    _nomController.dispose();
    _prenomController.dispose();
    _ribController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return RefreshIndicator(
      onRefresh: _fetchData,
      child: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text('Bénéficiaires', style: Theme.of(context).textTheme.headlineSmall),
              DropdownButton<BeneficiaireType?>(
                value: _filter,
                hint: const Text('Filtrer'),
                items: const [
                  DropdownMenuItem(value: null, child: Text('Tous')),
                  DropdownMenuItem(value: BeneficiaireType.physique, child: Text('Physique')),
                  DropdownMenuItem(value: BeneficiaireType.morale, child: Text('Morale')),
                ],
                onChanged: (value) {
                  setState(() => _filter = value);
                  _fetchData();
                },
              ),
            ],
          ),
          const SizedBox(height: 12),
          if (_error != null)
            Card(
              color: Colors.red.shade50,
              child: Padding(
                padding: const EdgeInsets.all(12),
                child: Text(_error!, style: TextStyle(color: Colors.red.shade900)),
              ),
            ),
          if (_loading)
            const Padding(
              padding: EdgeInsets.symmetric(vertical: 40),
              child: Center(child: CircularProgressIndicator()),
            )
          else
            ..._items.map((benef) => Card(
                  child: ListTile(
                    title: Text('${benef.prenom} ${benef.nom}'),
                    subtitle: Text(benef.rib),
                    trailing: Chip(
                      label: Text(benef.type == BeneficiaireType.morale ? 'Morale' : 'Physique'),
                      backgroundColor: benef.type == BeneficiaireType.morale ? Colors.pink.shade50 : Colors.blue.shade50,
                    ),
                  ),
                )),
          const SizedBox(height: 24),
          Text('Ajouter un bénéficiaire', style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 12),
          TextField(
            controller: _nomController,
            decoration: const InputDecoration(labelText: 'Nom'),
          ),
          const SizedBox(height: 8),
          TextField(
            controller: _prenomController,
            decoration: const InputDecoration(labelText: 'Prénom'),
          ),
          const SizedBox(height: 8),
          TextField(
            controller: _ribController,
            decoration: const InputDecoration(labelText: 'RIB'),
          ),
          const SizedBox(height: 8),
          DropdownMenu<BeneficiaireType>(
            initialSelection: _formType,
            label: const Text('Type'),
            dropdownMenuEntries: const [
              DropdownMenuEntry(value: BeneficiaireType.physique, label: 'Physique'),
              DropdownMenuEntry(value: BeneficiaireType.morale, label: 'Morale'),
            ],
            onSelected: (value) => setState(() => _formType = value ?? BeneficiaireType.physique),
          ),
          const SizedBox(height: 12),
          ElevatedButton.icon(
            onPressed: _saving ? null : _submit,
            icon: const Icon(Icons.person_add_alt_1),
            label: Text(_saving ? 'Enregistrement...' : 'Enregistrer'),
          ),
        ],
      ),
    );
  }
}
