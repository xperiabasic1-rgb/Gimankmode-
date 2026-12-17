import importlib.util
import pathlib
import tempfile
import unittest

MODULE = pathlib.Path(__file__).resolve().parents[1] / "tools" / "decoded_dependency_audit.py"
SPEC = importlib.util.spec_from_file_location("decoded_dependency_audit", MODULE)
AUDIT = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(AUDIT)

class DependencyAuditTests(unittest.TestCase):
    def test_layout_reference_pattern(self):
        matches = AUDIT.PATTERNS["layout_inflation"].findall(
            "setContentView(R.layout.activity_game_home); inflater.inflate(R.layout.panel_fps, parent)"
        )
        self.assertEqual(matches, ["activity_game_home", "panel_fps"])

    def test_oem_callsite_patterns(self):
        self.assertRegex("ICOSASDKManager.getCurGpuFreq()", AUDIT.PATTERNS["fps_gpu"])
        self.assertRegex("bindService(intent, connection, 0)", AUDIT.PATTERNS["cosa_binding"])
        self.assertRegex("System.loadLibrary(\"oplusgame\")", AUDIT.PATTERNS["native_loading"])

    def test_manifest_component_and_permission_extraction(self):
        xml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.oplus.games">
          <uses-permission android:name="com.oplus.permission.TEST"/>
          <application android:name="business.GameSpaceApplication">
            <activity android:name="business.module.desktop.JumpSpaceActivity" android:exported="true">
              <intent-filter><action android:name="android.intent.action.MAIN"/></intent-filter>
            </activity>
            <service android:name="business.GameDockService" android:permission="com.oplus.permission.TEST"/>
          </application>
        </manifest>"""
        with tempfile.TemporaryDirectory() as tmp:
            path = pathlib.Path(tmp) / "AndroidManifest.xml"
            path.write_text(xml, encoding="utf-8")
            result = AUDIT.read_manifest(path)
        self.assertEqual(result["package"], "com.oplus.games")
        self.assertEqual(result["application"]["name"], "business.GameSpaceApplication")
        self.assertEqual(len(result["components"]), 2)
        self.assertIn("com.oplus.permission.TEST", result["permissions"])

if __name__ == "__main__":
    unittest.main()
