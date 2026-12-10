"""Validate package identity and certificate without exposing private key material."""
import hashlib, os, pathlib, subprocess, sys, zipfile
apk=pathlib.Path(sys.argv[1])
tools=pathlib.Path(os.environ['ANDROID_HOME'])/'build-tools/36.0.0'
cert=subprocess.check_output([str(tools/'apksigner'),'verify','--verbose','--print-certs',str(apk)],text=True)
assert 'Signer #1 certificate SHA-256 digest: 7b7393b72fb15a70c957e5911a0169a4dc057bb26657ec27e2b0c71f7861b78e' in cert,'Signing identity changed'
info=subprocess.check_output([str(tools/'aapt'),'dump','badging',str(apk)],text=True)
assert "name='me.magnum.melondualds.playstore.wiids'" in info,'Unexpected app id'
assert "application-label:'Watermelon DS Connect'" in info,'Unexpected app name'
with zipfile.ZipFile(apk) as z:
    assert z.testzip() is None
    abis={n.split('/')[1] for n in z.namelist() if n.startswith('lib/') and n.endswith('.so')}
    assert abis=={'arm64-v8a'},abis
report='\n'.join(x for x in info.splitlines() if x.startswith(('package:','application-label:','native-code:','sdkVersion:','targetSdkVersion:')))+'\n\n'+cert
(apk.parent/'APK-VERIFICATION.txt').write_text(report)
print(report)
