import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;

import '../models/beneficiaire.dart';
import '../models/virement.dart';

class ApiClient {
  ApiClient({http.Client? client, String? baseUrl})
      : _client = client ?? http.Client(),
        baseUrl = baseUrl ??
            (() {
              const env = String.fromEnvironment('API_BASE_URL', defaultValue: '');
              return env.isEmpty ? _defaultBaseUrl : env;
            })();

  final http.Client _client;
  final String baseUrl;

  static String get _defaultBaseUrl {
    if (kIsWeb) return 'http://localhost:8888';
    if (defaultTargetPlatform == TargetPlatform.android) {
      return 'http://10.0.2.2:8888';
    }
    return 'http://localhost:8888';
  }

  Uri _uri(String path, [Map<String, String>? params]) => Uri.parse('$baseUrl$path').replace(queryParameters: params);

  Future<List<Beneficiaire>> fetchBeneficiaires({BeneficiaireType? type}) async {
    final params = type != null ? {'type': type.apiValue} : null;
    final response = await _client.get(_uri('/beneficiaires', params));
    _ensureSuccess(response);
    final List<dynamic> data = jsonDecode(response.body) as List<dynamic>;
    return data.map((item) => Beneficiaire.fromJson(item as Map<String, dynamic>)).toList();
  }

  Future<Beneficiaire> createBeneficiaire(BeneficiaireInput input) async {
    final response = await _client.post(
      _uri('/beneficiaires'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(input.toJson()),
    );
    _ensureSuccess(response);
    return Beneficiaire.fromJson(jsonDecode(response.body) as Map<String, dynamic>);
  }

  Future<List<Virement>> fetchVirements({
    int? beneficiaireId,
    VirementType? type,
    DateTime? startDate,
    DateTime? endDate,
  }) async {
    final params = <String, String>{};
    if (beneficiaireId != null) params['beneficiaireId'] = '$beneficiaireId';
    if (type != null) params['type'] = type.apiValue;
    if (startDate != null && endDate != null) {
      params['startDate'] = startDate.toIso8601String();
      params['endDate'] = endDate.toIso8601String();
    }
    final response = await _client.get(_uri('/virements', params.isEmpty ? null : params));
    _ensureSuccess(response);
    final List<dynamic> data = jsonDecode(response.body) as List<dynamic>;
    return data.map((item) => Virement.fromJson(item as Map<String, dynamic>)).toList();
  }

  Future<Virement> createVirement(VirementInput input) async {
    final response = await _client.post(
      _uri('/virements'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(input.toJson()),
    );
    _ensureSuccess(response);
    return Virement.fromJson(jsonDecode(response.body) as Map<String, dynamic>);
  }

  void _ensureSuccess(http.Response response) {
    if (response.statusCode >= 400) {
      throw Exception('Erreur API (${response.statusCode}): ${response.body}');
    }
  }
}
