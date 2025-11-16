enum VirementType { normal, instantane }

extension VirementTypeMapper on VirementType {
  String get apiValue => name.toUpperCase();

  static VirementType fromApi(String value) {
    return value.toUpperCase() == 'INSTANTANE' ? VirementType.instantane : VirementType.normal;
  }
}

class Virement {
  const Virement({
    required this.id,
    required this.beneficiaireId,
    required this.sourceRib,
    required this.montant,
    required this.description,
    required this.dateVirement,
    required this.type,
  });

  final int id;
  final int beneficiaireId;
  final String sourceRib;
  final double montant;
  final String description;
  final DateTime dateVirement;
  final VirementType type;

  factory Virement.fromJson(Map<String, dynamic> json) {
    return Virement(
      id: json['id'] as int,
      beneficiaireId: json['beneficiaireId'] as int,
      sourceRib: json['sourceRib'] as String,
      montant: (json['montant'] as num).toDouble(),
      description: json['description'] as String,
      dateVirement: DateTime.parse(json['dateVirement'] as String),
      type: VirementTypeMapper.fromApi(json['type'] as String),
    );
  }
}

class VirementInput {
  VirementInput({
    required this.beneficiaireId,
    required this.sourceRib,
    required this.montant,
    required this.description,
    required this.dateVirement,
    this.type = VirementType.normal,
  });

  final int beneficiaireId;
  final String sourceRib;
  final double montant;
  final String description;
  final DateTime dateVirement;
  final VirementType type;

  Map<String, dynamic> toJson() => {
        'beneficiaireId': beneficiaireId,
        'sourceRib': sourceRib,
        'montant': montant,
        'description': description,
        'dateVirement': dateVirement.toIso8601String(),
        'type': type.apiValue,
      };
}
