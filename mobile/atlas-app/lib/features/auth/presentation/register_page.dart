import '../../../shared/widgets/atlas_placeholder_page.dart';

class RegisterPage extends AtlasPlaceholderPage {
  const RegisterPage({super.key})
      : super(
          title: 'RegisterPage',
          subtitle: 'User registration placeholder',
          actions: const <AtlasPlaceholderAction>[
            AtlasPlaceholderAction(label: 'Login', route: '/login'),
          ],
        );
}
