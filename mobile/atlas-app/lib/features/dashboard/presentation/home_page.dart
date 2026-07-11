import '../../../shared/widgets/atlas_placeholder_page.dart';

class HomePage extends AtlasPlaceholderPage {
  const HomePage({super.key})
      : super(
          title: 'HomePage',
          subtitle: 'Decision support workspace placeholder',
          actions: const <AtlasPlaceholderAction>[
            AtlasPlaceholderAction(label: 'Login', route: '/login'),
          ],
        );
}
