import '../../../shared/widgets/atlas_placeholder_page.dart';

class SplashPage extends AtlasPlaceholderPage {
  const SplashPage({super.key})
      : super(
          title: 'SplashPage',
          subtitle: 'Atlas technical bootstrap',
          actions: const <AtlasPlaceholderAction>[
            AtlasPlaceholderAction(label: 'Login', route: '/login'),
            AtlasPlaceholderAction(label: 'Register', route: '/register'),
            AtlasPlaceholderAction(label: 'Home', route: '/home'),
          ],
        );
}
