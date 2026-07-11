import '../../../shared/widgets/atlas_placeholder_page.dart';

class LoginPage extends AtlasPlaceholderPage {
  const LoginPage({super.key})
      : super(
          title: 'LoginPage',
          subtitle: 'Authentication flow placeholder',
          actions: const <AtlasPlaceholderAction>[
            AtlasPlaceholderAction(label: 'Register', route: '/register'),
            AtlasPlaceholderAction(label: 'Home', route: '/home'),
          ],
        );
}
