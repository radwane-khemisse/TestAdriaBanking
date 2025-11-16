import 'package:flutter/material.dart';

import '../models/beneficiaire.dart';
import '../models/virement.dart';
import '../services/api_client.dart';

class VirementsScreen extends StatefulWidget {
  const VirementsScreen({super.key, required this.apiClient});

  final ApiClient apiClient;

  @override
  State<VirementsScreen> createState() => _VirementsScreenState();
}

class _VirementsScreenState extends State<VirementsScreen> {
  List<Virement> _virements = [];
  List<Beneficiaire> _beneficiaires = [];
  bool _loading = false;
  bool _saving = false;
  String? _error;

  final _beneficiaireFilter = ValueNotifier<int?>(null);
  final _typeFilter = ValueNotifier<VirementType?>(null);
  DateTimeRange? _dateRange;

  final _sourceRibController = TextEditingController();
  final _montantController = TextEditingController(text: '100');
  final _descriptionController = TextEditingController();
  int? _selectedBeneficiaireId;
  VirementType _selectedType = VirementType.normal;
  DateTime _selectedDate = DateTime.now();

  @override
  void initState() {
    super.initState();
    _bootstrap();
  }

  Future<void> _bootstrap() async {
    if (!mounted) return;
    setState(() => _loading = true);
    try {
      final beneficiaires = await widget.apiClient.fetchBeneficiaires();
      if (mounted) {
        setState(() => _beneficiaires = beneficiaires);
      }
      await _loadVirements();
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

  Future<void> _loadVirements() async {
    if (!mounted) return;
    setState(() {
      _error = null;
      _loading = true;
    });
    try {
      final virements = await widget.apiClient.fetchVirements(
        beneficiaireId: _beneficiaireFilter.value,
        type: _typeFilter.value,
        startDate: _dateRange?.start,
        endDate: _dateRange?.end,
      );
      if (mounted) {
        setState(() => _virements = virements);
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
    if (_selectedBeneficiaireId == null || _sourceRibController.text.length < 10 || _descriptionController.text.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Merci de renseigner tous les champs.')));
      return;
    }
    if (!mounted) return;
    setState(() => _saving = true);
    try {
      await widget.apiClient.createVirement(
        VirementInput(
          beneficiaireId: _selectedBeneficiaireId!,
          sourceRib: _sourceRibController.text.trim(),
          montant: double.tryParse(_montantController.text) ?? 0,
          description: _descriptionController.text.trim(),
          dateVirement: _selectedDate,
          type: _selectedType,
        ),
      );
      _sourceRibController.clear();
      _montantController.text = '100';
      _descriptionController.clear();
      _selectedBeneficiaireId = null;
      _selectedType = VirementType.normal;
      _selectedDate = DateTime.now();
      await _loadVirements();
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Virement créé.')));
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
    _sourceRibController.dispose();
    _montantController.dispose();
    _descriptionController.dispose();
    _beneficiaireFilter.dispose();
    _typeFilter.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return RefreshIndicator(
      onRefresh: _loadVirements,
      child: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Text('Virements', style: Theme.of(context).textTheme.headlineSmall),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              DropdownButton<int?>(
                hint: const Text('Bénéficiaire'),
                value: _beneficiaireFilter.value,
                items: [
                  const DropdownMenuItem(value: null, child: Text('Tous')),
                  ..._beneficiaires.map((b) => DropdownMenuItem(value: b.id, child: Text('${b.prenom} ${b.nom}'))),
                ],
                onChanged: (value) {
                  _beneficiaireFilter.value = value;
                  _loadVirements();
                },
              ),
              DropdownButton<VirementType?>(
                hint: const Text('Type'),
                value: _typeFilter.value,
                items: const [
                  DropdownMenuItem(value: null, child: Text('Tous')),
                  DropdownMenuItem(value: VirementType.normal, child: Text('Normal')),
                  DropdownMenuItem(value: VirementType.instantane, child: Text('Instantané')),
                ],
                onChanged: (value) {
                  _typeFilter.value = value;
                  _loadVirements();
                },
              ),
              OutlinedButton.icon(
                icon: const Icon(Icons.date_range),
                label: Text(
                    _dateRange == null ? 'Plage de dates' : '${_dateRange!.start.toLocal().toIso8601String().split("T").first} → ${_dateRange!.end.toLocal().toIso8601String().split("T").first}'),
                onPressed: () async {
                  final now = DateTime.now();
                  final picked = await showDateRangePicker(
                    context: context,
                    firstDate: DateTime(now.year - 1),
                    lastDate: DateTime(now.year + 1),
                    initialDateRange: _dateRange,
                  );
                  if (picked != null) {
                    setState(() => _dateRange = picked);
                    _loadVirements();
                  }
                },
              ),
              if (_dateRange != null)
                TextButton(
                  onPressed: () {
                    setState(() => _dateRange = null);
                    _loadVirements();
                  },
                  child: const Text('Réinitialiser'),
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
            ..._virements.map(
              (virement) => Card(
                child: ListTile(
                  title: Text(virement.description),
                  subtitle: Text('Bénéficiaire: ${virement.beneficiaireId} - ${virement.sourceRib}\n${virement.dateVirement.toLocal()}'),
                  trailing: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text('${virement.montant.toStringAsFixed(2)} MAD', style: const TextStyle(fontWeight: FontWeight.bold)),
                      Chip(
                        label: Text(virement.type == VirementType.instantane ? 'Instantané' : 'Normal'),
                        backgroundColor:
                            virement.type == VirementType.instantane ? Colors.orange.shade50 : Colors.green.shade50,
                      )
                    ],
                  ),
                ),
              ),
            ),
          const SizedBox(height: 24),
          Text('Programmer un virement', style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 12),
          DropdownMenu<int>(
            initialSelection: _selectedBeneficiaireId,
            label: const Text('Bénéficiaire'),
            dropdownMenuEntries: _beneficiaires
                .map((b) => DropdownMenuEntry(value: b.id, label: '${b.prenom} ${b.nom}'))
                .toList(),
            onSelected: (value) => setState(() => _selectedBeneficiaireId = value),
          ),
          const SizedBox(height: 8),
          TextField(
            controller: _sourceRibController,
            decoration: const InputDecoration(labelText: 'RIB source'),
          ),
          const SizedBox(height: 8),
          TextField(
            controller: _montantController,
            keyboardType: TextInputType.number,
            decoration: const InputDecoration(labelText: 'Montant (MAD)'),
          ),
          const SizedBox(height: 8),
          TextField(
            controller: _descriptionController,
            decoration: const InputDecoration(labelText: 'Description'),
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: DropdownMenu<VirementType>(
                  initialSelection: _selectedType,
                  label: const Text('Type'),
                  dropdownMenuEntries: const [
                    DropdownMenuEntry(value: VirementType.normal, label: 'Normal'),
                    DropdownMenuEntry(value: VirementType.instantane, label: 'Instantané'),
                  ],
                  onSelected: (value) => setState(() => _selectedType = value ?? VirementType.normal),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: OutlinedButton(
                  onPressed: () async {
                    final picked = await showDatePicker(
                      context: context,
                      firstDate: DateTime.now().subtract(const Duration(days: 1)),
                      lastDate: DateTime.now().add(const Duration(days: 365)),
                      initialDate: _selectedDate,
                    );
                    if (picked != null) {
                      setState(() => _selectedDate = picked);
                    }
                  },
                  child: Text('Date: ${_selectedDate.toLocal().toIso8601String().split("T").first}'),
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          ElevatedButton.icon(
            onPressed: _saving ? null : _submit,
            icon: const Icon(Icons.send),
            label: Text(_saving ? 'Envoi...' : 'Valider'),
          )
        ],
      ),
    );
  }
}
