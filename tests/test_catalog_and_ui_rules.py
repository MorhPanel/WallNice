import json
import re
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]


def read_text(relative_path):
    return (ROOT / relative_path).read_text(encoding="utf-8")


def read_json(relative_path):
    return json.loads(read_text(relative_path))


class CatalogAndUiRuleTests(unittest.TestCase):
    def test_amoled_flag_does_not_overlap_anime_or_gym(self):
        catalog = read_json("catalog.json")
        for item in catalog["wallpapers"]:
            if item.get("isAmoled"):
                self.assertIn(
                    item.get("category", "").lower(),
                    {"amoled", "amoled 4k"},
                    f"Unexpected isAmoled on non-AMOLED category: {item}",
                )

    def test_sorting_and_zero_comments_policy_holds(self):
        repo = read_text("android/app/src/main/java/com/morhpanel/nekowall/data/repository/WallpaperRepository.kt")
        self.assertIn("sortedByDescending { it.addedAtEpochSeconds }", repo)

        for rel in (
            "android/app/src/main/java/com/morhpanel/nekowall/data/models/WallpaperItem.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/data/models/UserCollection.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/data/repository/WallpaperRepository.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/data/repository/CollectionManager.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/data/repository/PlaylistManager.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/data/repository/WallNicePreferences.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/ui/components/WallNiceComponents.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/ui/components/CollectionComponents.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/ui/components/BottomNavBar.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/ui/components/WallpaperCard.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/ui/screens/HomeScreen.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/ui/screens/PreviewScreen.kt",
            "android/app/src/main/java/com/morhpanel/nekowall/ui/screens/SettingsScreen.kt",
        ):
            src = read_text(rel)
            stripped = re.sub(r'"(?:\\.|[^"\\])*"', '""', src)
            self.assertNotIn("//", stripped, f"Line comment found in {rel}")
            self.assertNotIn("/*", stripped, f"Block comment found in {rel}")

    def test_collections_and_folder_rotation_rules(self):
        nav = read_text("android/app/src/main/java/com/morhpanel/nekowall/ui/components/BottomNavBar.kt")
        collection_mgr = read_text("android/app/src/main/java/com/morhpanel/nekowall/data/repository/CollectionManager.kt")
        playlist_mgr = read_text("android/app/src/main/java/com/morhpanel/nekowall/data/repository/PlaylistManager.kt")
        preview = read_text("android/app/src/main/java/com/morhpanel/nekowall/ui/screens/PreviewScreen.kt")
        home = read_text("android/app/src/main/java/com/morhpanel/nekowall/ui/screens/HomeScreen.kt")

        self.assertIn("COLLECTIONS(", nav)
        self.assertNotIn("FAVORITES(", nav)
        self.assertIn("object CollectionManager", collection_mgr)
        self.assertIn("createCollection", collection_mgr)
        self.assertIn("renameCollection", collection_mgr)
        self.assertIn("deleteCollection", collection_mgr)
        self.assertIn("pruneMissingWallpapers", collection_mgr)
        self.assertIn("activateCollectionRotation", playlist_mgr)
        self.assertIn("AddToCollectionDialog", preview)
        self.assertNotIn("Add to Playlist", preview)
        self.assertIn("activeCollectionId by rememberSaveable", home)
        self.assertIn("CollectionCard", home)


if __name__ == "__main__":
    unittest.main()
