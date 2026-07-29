import 'package:flutter_riverpod/flutter_riverpod.dart';

enum DataDomain { finance, driver }

class DataChangeEvent {
  const DataChangeEvent({required this.domain, required this.revision});
  final DataDomain domain;
  final int revision;
}

final dataChangeEventProvider =
    NotifierProvider<DataChangeEventNotifier, DataChangeEvent?>(
        DataChangeEventNotifier.new);

class DataChangeEventNotifier extends Notifier<DataChangeEvent?> {
  int _revision = 0;
  @override
  DataChangeEvent? build() => null;
  void publish(DataDomain domain) {
    state = DataChangeEvent(domain: domain, revision: ++_revision);
  }
}
