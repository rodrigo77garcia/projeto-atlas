import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../../core/error/app_exception.dart';
import '../../../../core/network/network_providers.dart';
import '../../data/repositories/profile_repository_impl.dart';
import '../../domain/entities/driver_profile.dart';
import '../../domain/repositories/profile_repository.dart';

enum ProfileStatus { initial, loading, loaded, failure }

class ProfileState {
  const ProfileState(
      {required this.status, this.profile, this.message, this.saving = false});
  const ProfileState.initial() : this(status: ProfileStatus.initial);
  final ProfileStatus status;
  final DriverProfile? profile;
  final String? message;
  final bool saving;
}

final profileRepositoryProvider = Provider<ProfileRepository>(
    (ref) => ProfileRepositoryImpl(ref.watch(dioProvider)));
final profileControllerProvider =
    NotifierProvider<ProfileController, ProfileState>(ProfileController.new);

class ProfileController extends Notifier<ProfileState> {
  @override
  ProfileState build() => const ProfileState.initial();
  Future<void> load() async {
    state = ProfileState(status: ProfileStatus.loading, profile: state.profile);
    try {
      final value =
          await ref.read(profileRepositoryProvider).getDriverProfile();
      state = ProfileState(status: ProfileStatus.loaded, profile: value);
    } on AppException catch (error) {
      state =
          ProfileState(status: ProfileStatus.failure, message: error.message);
    }
  }

  Future<String?> save(
      {required String workMode,
      required int weeklyHours,
      String? city}) async {
    state = ProfileState(
        status: state.status, profile: state.profile, saving: true);
    try {
      final value = await ref.read(profileRepositoryProvider).saveDriverProfile(
          workMode: workMode, weeklyHours: weeklyHours, city: city);
      state = ProfileState(status: ProfileStatus.loaded, profile: value);
      return null;
    } on AppException catch (error) {
      state = ProfileState(
          status: ProfileStatus.failure,
          profile: state.profile,
          message: error.message);
      return error.message;
    }
  }
}
