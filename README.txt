CreatorS Totem Pop - Fabric 1.21.4
==================================

JAK ZBUDOWAĆ .JAR (GitHub, bez instalowania niczego):
1. Utwórz nowe repo na GitHubie.
2. Wrzuć do niego CAŁĄ zawartość tego folderu (razem z ukrytym folderem .github!).
   Najprościej: "Add file" -> "Upload files" i przeciągnij wszystko.
3. Wejdź w zakładkę Actions -> "Build mod" (odpali się sam po wrzuceniu).
4. Gdy będzie zielony ptaszek, kliknij w build -> na dole "Artifacts" -> CreatorS-TotemPop.
5. Z zipa weź .jar i wrzuć do .minecraft/mods (potrzebne też Fabric API).

W GRZE:
- Klawisz J = menu "Totem Pop Settings" (zmienisz w Opcje -> Sterowanie).
- Animacja: Vanilla, Wir, Spadanie z góry, Upadek w dół, Zbliżenie, Trzęsienie,
  Wjazd z boku, Obrót 3D, Bicie serca, Wyskok z dołu, Losowa.
- Animation speed 0.5x-3x, Rozmiar 50-200%, Głośność.
- Lista dźwięków: kliknij, żeby włączyć/wyłączyć. Kilka włączonych = losowy przy każdym popie.
  Nic nie włączone = zwykły dźwięk totemu.
- Play full song: OFF = dźwięk urywa się razem z animacją.
- "Test popu" = podgląd bez umierania.

WYGLĄD TOTEMU (tekstura):
- Użyj paczki CreatorS-Totem-Pack.zip (wrzuć do .minecraft/resourcepacks i włącz).
- Swój obrazek wrzuć jako:  assets/minecraft/textures/item/totem_of_undying.png
  Musi być KWADRATOWY, z przezroczystym tłem (PNG), np. 64x64, 128x128 lub 256x256.

WŁASNE PIOSENKI / DŹWIĘKI:
- Zamień plik na .ogg (np. Audacity: Plik -> Eksportuj -> OGG, albo dowolny konwerter mp3->ogg).
- Nazwij custom1.ogg ... custom8.ogg i wrzuć do paczki:
  assets/creators_totempop/sounds/
- Nazwy w menu ustawisz w .minecraft/config/creators_totempop.json -> "customNames",
  np. "custom1": "DEMON'S SHOT".
