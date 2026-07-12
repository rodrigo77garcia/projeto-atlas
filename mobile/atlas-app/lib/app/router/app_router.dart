import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../features/auth/presentation/pages/login_page.dart';
import '../../features/auth/presentation/pages/register_page.dart';
import '../../features/auth/presentation/providers/auth_controller.dart';
import '../../features/auth/presentation/providers/auth_state.dart';
import '../../features/dashboard/presentation/pages/home_page.dart';
import '../../features/dashboard/presentation/pages/splash_page.dart';
import '../../features/driver/presentation/pages/driver_page.dart';
import '../../features/finance/presentation/pages/finance_page.dart';
import '../../features/profile/presentation/pages/profile_page.dart';
import '../../shared/widgets/authenticated_shell.dart';

final appInitialLocationProvider = Provider<String>((ref) => '/');

final appRouterProvider = Provider<GoRouter>((ref) {
  final refreshListenable = AuthRouterRefresh(ref);

  ref.onDispose(refreshListenable.dispose);

  return GoRouter(
    initialLocation: ref.watch(appInitialLocationProvider),
    refreshListenable: refreshListenable,
    redirect: (context, state) {
      final authState = refreshListenable.authState;
      final location = state.matchedLocation;
      final isPublicAuthRoute = location == '/login' || location == '/register';

      if (authState.status == AuthStatus.initial ||
          authState.status == AuthStatus.loading) {
        return null;
      }

      if (authState.isAuthenticated) {
        return isPublicAuthRoute || location == '/' ? '/home' : null;
      }

      if (isPublicAuthRoute) {
        return null;
      }

      return '/login';
    },
    routes: <RouteBase>[
      GoRoute(
        path: '/',
        name: 'splash',
        builder: (context, state) => const SplashPage(),
      ),
      GoRoute(
        path: '/login',
        name: 'login',
        builder: (context, state) => const LoginPage(),
      ),
      GoRoute(
        path: '/register',
        name: 'register',
        builder: (context, state) => const RegisterPage(),
      ),
      StatefulShellRoute.indexedStack(
        builder: (context, state, navigationShell) {
          return AuthenticatedShell(navigationShell: navigationShell);
        },
        branches: <StatefulShellBranch>[
          StatefulShellBranch(
            routes: <RouteBase>[
              GoRoute(
                path: '/home',
                name: 'home',
                builder: (context, state) => const HomePage(),
              ),
            ],
          ),
          StatefulShellBranch(
            routes: <RouteBase>[
              GoRoute(
                path: '/finance',
                name: 'finance',
                builder: (context, state) => const FinancePage(),
              ),
            ],
          ),
          StatefulShellBranch(
            routes: <RouteBase>[
              GoRoute(
                path: '/driver',
                name: 'driver',
                builder: (context, state) => const DriverPage(),
              ),
            ],
          ),
          StatefulShellBranch(
            routes: <RouteBase>[
              GoRoute(
                path: '/profile',
                name: 'profile',
                builder: (context, state) => const ProfilePage(),
              ),
            ],
          ),
        ],
      ),
    ],
  );
});

class AuthRouterRefresh extends ChangeNotifier {
  AuthRouterRefresh(Ref ref) : authState = ref.read(authControllerProvider) {
    _subscription = ref.listen<AuthState>(
      authControllerProvider,
      (_, next) {
        authState = next;
        notifyListeners();
      },
    );
  }

  AuthState authState;

  late final ProviderSubscription<AuthState> _subscription;

  @override
  void dispose() {
    _subscription.close();
    super.dispose();
  }
}
