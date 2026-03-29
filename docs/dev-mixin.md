# Listify geliştirici notları — ekran ve klavye

Yeni bir **Screen** veya **metin alanı içeren widget** eklerken aşağıdakileri kontrol edin; aksi halde yazı girişi veya odak beklenmedik şekilde çalışmaz.

## Mixin kaydı

- Yeni mixin sınıfını [`listify.mixins.json`](../src/main/resources/listify.mixins.json) içindeki `client` listesine ekleyin.

## Klavye ve karakter akışı

1. **`Screen.keyPressed`** — Popup veya özel widget için tuşlar (`Enter`, `Esc`, silme vb.) [`ScreenKeyboardMixin`](../src/main/java/com/listify/mixin/ScreenKeyboardMixin.java) üzerinden `Screen` başına enjekte edilir; ilgili ekran arayüzü (`IMultiplayerScreenMixin` / `ISelectWorldScreenMixin`) popup’a iletir.

2. **`Keyboard.onChar`** — Yazı karakterleri [`KeyboardMixin`](../src/main/java/com/listify/mixin/KeyboardMixin.java) ile yakalanır; popup görünürken vanilla odak (arama kutusu, liste) yerine popup’taki `TextFieldWidget` beslenir.

Yeni bir **ana menü ekranı** ve aynı kalıpta popup ekliyorsanız:

- Arayüze `listify$handlePopupKeyPressed` / `listify$handlePopupCharTyped` / `listify$isNewFolderPopupVisible` benzeri yöntemler ekleyin veya mevcut yardımcıları kullanın.
- Gerekirse `ScreenKeyboardMixin` ve `KeyboardMixin` içinde yeni ekran tipi için `instanceof` dalı ekleyin.

## Yedekleme ekranı

[`ListifyBackupScreen`](../src/main/java/com/listify/screen/ListifyBackupScreen.java) standart `Screen`; ek mixin gerekmez. Dosya yolu `java.nio.file.Path` ile verilir (`config/listify/` altında varsayılan dosya adları `FolderManager` içindedir).
