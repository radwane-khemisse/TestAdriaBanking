enum BeneficiaireType { physique, morale }

extension BeneficiaireTypeMapper on BeneficiaireType {
  String get apiValue => name.toUpperCase();

  static BeneficiaireType fromApi(String value) {
    return value.toUpperCase() == 'MORALE' ? BeneficiaireType.morale : BeneficiaireType.physique;
  }
}

class Beneficiaire {
  const Beneficiaire({
    required this.id,
    required this.nom,
    required this.prenom,
    required this.rib,
    required this.type,
  });

  final int id;
  final String nom;
  final String prenom;
  final String rib;
  final BeneficiaireType type;

  factory Beneficiaire.fromJson(Map<String, dynamic> json) {
    return Beneficiaire(
      id: json['id'] as int,
      nom: json['nom'] as String,
      prenom: json['prenom'] as String,
      rib: json['rib'] as String,
      type: BeneficiaireTypeMapper.fromApi(json['type'] as String),
    );
  }
}

class BeneficiaireInput {
  BeneficiaireInput({
    required this.nom,
    required this.prenom,
    required this.rib,
    this.type = BeneficiaireType.physique,
  });

  final String nom;
  final String prenom;
  final String rib;
  final BeneficiaireType type;

  Map<String, dynamic> toJson() => {
        'nom': nom,
        'prenom': prenom,
        'rib': rib,
        'type': type.apiValue,
      };
}
