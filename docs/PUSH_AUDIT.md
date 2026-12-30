# Audyt gotowości zapisu — punkt 78

Stan 25.12.2026: HEAD main `4322e923031ed14f9c464d60a3820a95dd29534d` (wg weryfikacji z punktów 68–77; w punkcie 78 nie wykonywano żadnego zapisu ani próby zapisu na GitHub). Nic z punktów 1–78 nie jest na main. 381 testów uruchomionych lokalnie 24.12.2026: 381/381 (369 Kotlin + 12 Node, docs/TEST_RUN.md); APK debug zbudowany w punkcie 77 (17 102 538 B, bez uprawnienia INTERNET, docs/APK_BUILD.md). Zapis dotąd odrzucany 403 „Resource not accessible by integration" przy zatwierdzonych kartach = brak Contents: write w instalacji GitHub App. Zapisu NIE ponawiamy, dopóki Andrzej nie potwierdzi zmiany uprawnienia („zmienione"). Repo Server bez zmian.

## Metoda (przeliczone od zera w punkcie 78)

- Przeliczono wszystkie pliki katalogów `punkt1` … `punkt77` (740 plików) oraz 4 pliki punktu 78; ścieżka poniżej = ścieżka docelowa w repo Gra-dla-par.
- Każdy plik sklasyfikowano przez ścisłe dekodowanie UTF-8: tekst = dekoduje się jako UTF-8 i nie zawiera bajtu NUL (721 plików punktów 1–77 spełnia oba warunki; żaden plik tekstowy nie zawiera NUL, żaden nie jest pusty); binarium = nie dekoduje się jako UTF-8.
- Kanały: tekst przez push_files (tylko UTF-8), binaria osobnym kanałem.
- Wyłączenia: punkt 39 w całości (4 pliki, wycofany), PNG punktu 61 (5 plików, zastąpione grafikami Prestige punktu 65), katalogi `preview/` punktów 64 i 66 (4 pliki, podglądy lokalne).
- Poprawki względem audytu punktu 77: tamten dokument kończył się sekcją punktu 76 (brak sekcji 77), w treści mówił o zapisie 1→76, a podsumowanie 669/6/13 pochodziło z punktu 68 i stało w środku dokumentu (przed sekcją 69). Listy plików punktów 1–76 były zgodne ze stanem katalogów; błędne były tylko zakres i sumy. W tym dokumencie sekcje obejmują 1–78, a podsumowanie jest na końcu.

## Kolejność i kanały

- Zapis ściśle 1 → 78, każdy punkt osobnym commitem na main; bez punktu 39.
- Punkt 41 w kilku commitach wg katalogów server-ultra/ (380 plików: 372 kopii Server + MANIFEST/PROVENANCE + docs).
- Binaria osobnym kanałem (push_files tylko UTF-8): server-ultra/samples/xor-neural.onnx (punkt 41) oraz 5 PNG Prestige z punktu 65 (store-assets/).
- Nie zapisujemy: punkt 39, PNG punktu 61 (zastąpione przez 65), katalogi preview/ punktów 64 i 66.
- Po każdym commicie weryfikacja list_commits (HEAD rośnie); przy HTTP 429 twardy stop bez obchodzenia.

## Odblokowanie Contents: write — checklista dla Andrzeja

1. Otwórz https://github.com/apps/meta-muse-ai/installations/new (instalacja aplikacji Muse).
2. Upewnij się, że instalacja jest na koncie **mojealterego** (nie inne konto/organizacja).
3. Na liście repozytoriów zaznacz **Gra-dla-par** (albo wszystkie repozytoria) i zapisz (Save).
4. Jeśli GitHub pokaże prośbę o akceptację zmienionych uprawnień aplikacji (Contents: write) — zaakceptuj.
5. Wróć do czatu i napisz „zmienione" — dopiero wtedy ponowimy zapis punktu 1 i po weryfikacji HEAD zapiszemy 2 → 78 w kolejności.

## Pliki każdego punktu

### Punkt 1 — 2 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/CardCatalog.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/CardCatalogTest.kt` — tekst — push_files

### Punkt 2 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/GameStatistics.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/GameStatisticsTest.kt` — tekst — push_files

### Punkt 3 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/GameEngine.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/JourneyTilesTest.kt` — tekst — push_files

### Punkt 4 — 3 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 5 — 1 plików

- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files

### Punkt 6 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/Achievements.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/AchievementsTest.kt` — tekst — push_files

### Punkt 7 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt` — tekst — push_files

### Punkt 8 — 6 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/PRIVACY.md` — tekst — push_files
- `docs/RELEASE.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `docs/STORE_LISTING.md` — tekst — push_files

### Punkt 9 — 4 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/FeedbackPolicy.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameFeedback.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/FeedbackPolicyTest.kt` — tekst — push_files

### Punkt 10 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/EveningPlan.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/EveningPlanTest.kt` — tekst — push_files

### Punkt 11 — 2 plików

- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `docs/ACCESSIBILITY.md` — tekst — push_files

### Punkt 12 — 5 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/QA_TEST_PLAN.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `docs/STORE_ASSETS.md` — tekst — push_files

### Punkt 13 — 2 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/CardCatalog.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/CardCatalogTest.kt` — tekst — push_files

### Punkt 14 — 5 plików

- `app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/BackupCodec.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/BackupCodecTest.kt` — tekst — push_files

### Punkt 15 — 5 plików

- `app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/ui/GameStringsTest.kt` — tekst — push_files

### Punkt 16 — 4 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 17 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/TherapyBridge.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/TherapyBridgeTest.kt` — tekst — push_files

### Punkt 18 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/NeverGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/NeverGameTest.kt` — tekst — push_files

### Punkt 19 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/RoyalTruth.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/RoyalTruthTest.kt` — tekst — push_files

### Punkt 20 — 10 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/ChemiaGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/ChemiaGameTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/MARKET_NOTES.md` — tekst — push_files
- `docs/PRIVACY.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `docs/STORE_LISTING.md` — tekst — push_files

### Punkt 21 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/GameLibrary.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/GameLibraryTest.kt` — tekst — push_files

### Punkt 22 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/TalkFlirtDare.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/TalkFlirtDareTest.kt` — tekst — push_files

### Punkt 23 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/TendernessDice.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/TendernessDiceTest.kt` — tekst — push_files

### Punkt 24 — 7 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/VelvetLattice.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/VelvetLatticeTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 25 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineSession.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineSessionTest.kt` — tekst — push_files

### Punkt 26 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/GadgetControl.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/GadgetControlTest.kt` — tekst — push_files

### Punkt 27 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/DatingGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/DatingGameTest.kt` — tekst — push_files

### Punkt 28 — 10 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/SafeChat.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/SafeChatTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ONLINE_ARCHITECTURE.md` — tekst — push_files
- `docs/PRIVACY.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `docs/STORE_LISTING.md` — tekst — push_files

### Punkt 29 — 4 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/PlayingCards.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/PokerGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/PokerGameTest.kt` — tekst — push_files

### Punkt 30 — 4 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/BlackjackGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/WarGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/BlackjackWarTest.kt` — tekst — push_files

### Punkt 31 — 4 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/MakaoGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/RummyGame.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/MakaoRummyTest.kt` — tekst — push_files

### Punkt 32 — 9 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/GameLibrary.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineSession.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/GameLibraryTest.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineSessionTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 33 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineProtocol.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineProtocolTest.kt` — tekst — push_files
- `docs/API_CONTRACT.md` — tekst — push_files

### Punkt 34 — 11 plików

- `server/.env.example` — tekst — push_files
- `server/Dockerfile` — tekst — push_files
- `server/README.md` — tekst — push_files
- `server/package.json` — tekst — push_files
- `server/src/auth.js` — tekst — push_files
- `server/src/index.js` — tekst — push_files
- `server/src/logger.js` — tekst — push_files
- `server/src/protocol.js` — tekst — push_files
- `server/src/rateLimit.js` — tekst — push_files
- `server/src/rooms.js` — tekst — push_files
- `server/test/server.test.js` — tekst — push_files

### Punkt 35 — 5 plików

- `server/src/chatFilter.js` — tekst — push_files
- `server/src/matchmaking.js` — tekst — push_files
- `server/src/moderation.js` — tekst — push_files
- `server/src/privacy.js` — tekst — push_files
- `server/test/matchmaking.test.js` — tekst — push_files

### Punkt 36 — 6 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ONLINE_ARCHITECTURE.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `docs/SERVER_ROADMAP.md` — tekst — push_files

### Punkt 37 — 1 plików

- `docs/SERVER_INTEGRATION.md` — tekst — push_files

### Punkt 38 — 2 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/ServerAdapter.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/ServerAdapterTest.kt` — tekst — push_files

### Punkt 39 — 4 plików

- `server-repo/docs/GRA_DLA_PAR_GAME_SERVER.md` — NIE ZAPISYWAĆ (punkt wycofany)
- `server-repo/tests/test_game_compose_static.py` — NIE ZAPISYWAĆ (punkt wycofany)
- `server-repo/vps/compose.game.yaml` — NIE ZAPISYWAĆ (punkt wycofany)
- `server-repo/vps/game.env.example` — NIE ZAPISYWAĆ (punkt wycofany)

### Punkt 40 — 5 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `docs/SERVER_ROADMAP.md` — tekst — push_files

### Punkt 41 — 380 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `docs/SERVER_INTEGRATION.md` — tekst — push_files
- `docs/SERVER_ROADMAP.md` — tekst — push_files
- `server-ultra/.gitignore` — tekst — push_files
- `server-ultra/MANIFEST.md` — tekst — push_files
- `server-ultra/PROVENANCE.md` — tekst — push_files
- `server-ultra/README.md` — tekst — push_files
- `server-ultra/SHA256SUMS` — tekst — push_files
- `server-ultra/atlas/__init__.py` — tekst — push_files
- `server-ultra/atlas/artifacts.py` — tekst — push_files
- `server-ultra/atlas/audit.py` — tekst — push_files
- `server-ultra/atlas/authority_checkpoint.py` — tekst — push_files
- `server-ultra/atlas/capacity_fabric.py` — tekst — push_files
- `server-ultra/atlas/cli.py` — tekst — push_files
- `server-ultra/atlas/dint_calibration.py` — tekst — push_files
- `server-ultra/atlas/dint_routing.py` — tekst — push_files
- `server-ultra/atlas/dispatch.py` — tekst — push_files
- `server-ultra/atlas/dispatch_worker.py` — tekst — push_files
- `server-ultra/atlas/distributed_authority.py` — tekst — push_files
- `server-ultra/atlas/edge_enrollment.py` — tekst — push_files
- `server-ultra/atlas/egress_gate.py` — tekst — push_files
- `server-ultra/atlas/erasure_archive.py` — tekst — push_files
- `server-ultra/atlas/execution.py` — tekst — push_files
- `server-ultra/atlas/export_policy.py` — tekst — push_files
- `server-ultra/atlas/failover.py` — tekst — push_files
- `server-ultra/atlas/global_namespace.py` — tekst — push_files
- `server-ultra/atlas/gpu_fabric.py` — tekst — push_files
- `server-ultra/atlas/ha_authority.py` — tekst — push_files
- `server-ultra/atlas/ha_checkpoint.py` — tekst — push_files
- `server-ultra/atlas/hcp_artifacts.py` — tekst — push_files
- `server-ultra/atlas/hcp_connectome.py` — tekst — push_files
- `server-ultra/atlas/hcp_spectral.py` — tekst — push_files
- `server-ultra/atlas/llama_job.py` — tekst — push_files
- `server-ultra/atlas/locality_advisor.py` — tekst — push_files
- `server-ultra/atlas/merkle.py` — tekst — push_files
- `server-ultra/atlas/mesh.py` — tekst — push_files
- `server-ultra/atlas/modality_contracts.py` — tekst — push_files
- `server-ultra/atlas/multimodal.py` — tekst — push_files
- `server-ultra/atlas/neuro_executor.py` — tekst — push_files
- `server-ultra/atlas/neuro_model.py` — tekst — push_files
- `server-ultra/atlas/phaselease.py` — tekst — push_files
- `server-ultra/atlas/phaseshift.py` — tekst — push_files
- `server-ultra/atlas/phaseverify.py` — tekst — push_files
- `server-ultra/atlas/planner.py` — tekst — push_files
- `server-ultra/atlas/pooled_archive.py` — tekst — push_files
- `server-ultra/atlas/provider_registry.py` — tekst — push_files
- `server-ultra/atlas/quorum_simulation.py` — tekst — push_files
- `server-ultra/atlas/quota_ledger.py` — tekst — push_files
- `server-ultra/atlas/ransomware_recovery.py` — tekst — push_files
- `server-ultra/atlas/recovery.py` — tekst — push_files
- `server-ultra/atlas/reed_solomon.py` — tekst — push_files
- `server-ultra/atlas/remote.py` — tekst — push_files
- `server-ultra/atlas/replica_gateway.py` — tekst — push_files
- `server-ultra/atlas/replication.py` — tekst — push_files
- `server-ultra/atlas/replication_mesh.py` — tekst — push_files
- `server-ultra/atlas/replication_queue.py` — tekst — push_files
- `server-ultra/atlas/replication_receipt.py` — tekst — push_files
- `server-ultra/atlas/replication_worker.py` — tekst — push_files
- `server-ultra/atlas/runner.py` — tekst — push_files
- `server-ultra/atlas/runtime_gate.py` — tekst — push_files
- `server-ultra/atlas/scheduler.py` — tekst — push_files
- `server-ultra/atlas/secure_fabric.py` — tekst — push_files
- `server-ultra/atlas/server_ultra.py` — tekst — push_files
- `server-ultra/atlas/smb_channel_sim.py` — tekst — push_files
- `server-ultra/atlas/storage_cache.py` — tekst — push_files
- `server-ultra/atlas/storage_fabric.py` — tekst — push_files
- `server-ultra/atlas/storage_recovery.py` — tekst — push_files
- `server-ultra/atlas/storage_snapshot.py` — tekst — push_files
- `server-ultra/atlas/super_brain.py` — tekst — push_files
- `server-ultra/atlas/virtual_model.py` — tekst — push_files
- `server-ultra/atlas/workload_opt.py` — tekst — push_files
- `server-ultra/catalog/dint_calibration_v2.schema.json` — tekst — push_files
- `server-ultra/catalog/drive_inventory.json` — tekst — push_files
- `server-ultra/catalog/hcp_artifact_requirements.json` — tekst — push_files
- `server-ultra/catalog/model_roles.json` — tekst — push_files
- `server-ultra/catalog/neuro_model_registry.json` — tekst — push_files
- `server-ultra/catalog/nvidia_vgpu_lifecycle.json` — tekst — push_files
- `server-ultra/catalog/server_ultra_repositories.json` — tekst — push_files
- `server-ultra/cloud/backup.sh` — tekst — push_files
- `server-ultra/cloud/make_union.sh` — tekst — push_files
- `server-ultra/cloud/restore.sh` — tekst — push_files
- `server-ultra/docs/ANDROID_RUNBOOK.md` — tekst — push_files
- `server-ultra/docs/ARCHITECTURE.md` — tekst — push_files
- `server-ultra/docs/ATLAS_RESEARCH.md` — tekst — push_files
- `server-ultra/docs/ATLAS_RUNBOOK.md` — tekst — push_files
- `server-ultra/docs/BULK_CAS.md` — tekst — push_files
- `server-ultra/docs/CAPCTL.md` — tekst — push_files
- `server-ultra/docs/CHANGELOG.md` — tekst — push_files
- `server-ultra/docs/CLOUD_RUNBOOK.md` — tekst — push_files
- `server-ultra/docs/DINT_CALIBRATION.md` — tekst — push_files
- `server-ultra/docs/DISTRIBUTED_AUTHORITY.md` — tekst — push_files
- `server-ultra/docs/DOCKER_RUNTIME_SIMULATION.md` — tekst — push_files
- `server-ultra/docs/E12_PROVIDER_GATE.md` — tekst — push_files
- `server-ultra/docs/E13_QUOTA_GATE.md` — tekst — push_files
- `server-ultra/docs/E14_STORAGE.md` — tekst — push_files
- `server-ultra/docs/E14_VERIFICATION.md` — tekst — push_files
- `server-ultra/docs/E15_ERASURE.md` — tekst — push_files
- `server-ultra/docs/E15_VERIFICATION.md` — tekst — push_files
- `server-ultra/docs/E16_NAMESPACE.md` — tekst — push_files
- `server-ultra/docs/E17_EDGE_ENROLLMENT.md` — tekst — push_files
- `server-ultra/docs/E18_VIRTUAL_MODELS.md` — tekst — push_files
- `server-ultra/docs/E19B_EGRESS_GATE.md` — tekst — push_files
- `server-ultra/docs/E19_LOCALITY.md` — tekst — push_files
- `server-ultra/docs/E20_AUTHORITY_CHECKPOINT.md` — tekst — push_files
- `server-ultra/docs/E20_QUORUM_SIMULATION.md` — tekst — push_files
- `server-ultra/docs/E21_RANSOMWARE_RECOVERY.md` — tekst — push_files
- `server-ultra/docs/E22_CHANNEL_SIMULATION.md` — tekst — push_files
- `server-ultra/docs/E22_SMB_QUALIFICATION.md` — tekst — push_files
- `server-ultra/docs/EVOLUTION_11.md` — tekst — push_files
- `server-ultra/docs/EXECUTION.md` — tekst — push_files
- `server-ultra/docs/FAILOVER.md` — tekst — push_files
- `server-ultra/docs/GPU_FABRIC.md` — tekst — push_files
- `server-ultra/docs/HA_CONTROL_PLANE.md` — tekst — push_files
- `server-ultra/docs/HCP_PIPELINE.md` — tekst — push_files
- `server-ultra/docs/HYBRID_DISPATCH.md` — tekst — push_files
- `server-ultra/docs/LLAMA_PHASECHAT.md` — tekst — push_files
- `server-ultra/docs/MOBILE_REPORT_AUDIT.md` — tekst — push_files
- `server-ultra/docs/MOBILE_SMB.md` — tekst — push_files
- `server-ultra/docs/MODALITY_CONTRACTS.md` — tekst — push_files
- `server-ultra/docs/MTLS_MESH.md` — tekst — push_files
- `server-ultra/docs/MULTIMODAL.md` — tekst — push_files
- `server-ultra/docs/OCI_RUNTIME_PREFLIGHT.md` — tekst — push_files
- `server-ultra/docs/OMEGA_MCP_SERVER_ROADMAP.md` — tekst — push_files
- `server-ultra/docs/PERFORMANCE.md` — tekst — push_files
- `server-ultra/docs/PHASESHIFT_RESEARCH.md` — tekst — push_files
- `server-ultra/docs/PHASESHIFT_RUNBOOK.md` — tekst — push_files
- `server-ultra/docs/RECOVERY.md` — tekst — push_files
- `server-ultra/docs/RELEASE_INTEGRITY.md` — tekst — push_files
- `server-ultra/docs/RELIABLE_CHECKPOINTS.md` — tekst — push_files
- `server-ultra/docs/REPLICATION.md` — tekst — push_files
- `server-ultra/docs/REPLICA_GATEWAY.md` — tekst — push_files
- `server-ultra/docs/RETRY_POLICY.md` — tekst — push_files
- `server-ultra/docs/ROADMAP.md` — tekst — push_files
- `server-ultra/docs/ROADMAP_SERVER_ULTRA.md` — tekst — push_files
- `server-ultra/docs/RUNTIME_GATE.md` — tekst — push_files
- `server-ultra/docs/SCHEDULER.md` — tekst — push_files
- `server-ultra/docs/SECURITY.md` — tekst — push_files
- `server-ultra/docs/SERVER_ULTRA.md` — tekst — push_files
- `server-ultra/docs/SERVER_ULTRA_AUDIT_2026-12-19.md` — tekst — push_files
- `server-ultra/docs/SERVER_ULTRA_CONTRACT_REGISTER_2026-12-22.md` — tekst — push_files
- `server-ultra/docs/SERVER_ULTRA_M0_TRACEABILITY_2026-12-22.md` — tekst — push_files
- `server-ultra/docs/SMB_ACCESS_CAPACITY.md` — tekst — push_files
- `server-ultra/docs/SMB_SNAPSHOTS.md` — tekst — push_files
- `server-ultra/docs/SMB_STORAGE.md` — tekst — push_files
- `server-ultra/docs/STORAGE_CACHE.md` — tekst — push_files
- `server-ultra/docs/STORAGE_FABRIC.md` — tekst — push_files
- `server-ultra/docs/STORAGE_FAILOVER.md` — tekst — push_files
- `server-ultra/docs/SUPER_BRAIN.md` — tekst — push_files
- `server-ultra/docs/THREAT_MODEL.md` — tekst — push_files
- `server-ultra/docs/UNIVERSAL_BRAIN.md` — tekst — push_files
- `server-ultra/docs/VERIFICATION.md` — tekst — push_files
- `server-ultra/docs/VPS_RUNBOOK.md` — tekst — push_files
- `server-ultra/docs/WORKLOAD_OPT.md` — tekst — push_files
- `server-ultra/docs/ZERO_COST_FABRIC.md` — tekst — push_files
- `server-ultra/examples/nodes.json` — tekst — push_files
- `server-ultra/examples/phase_catalog.json` — tekst — push_files
- `server-ultra/examples/phase_nodes.json` — tekst — push_files
- `server-ultra/examples/phase_tasks.json` — tekst — push_files
- `server-ultra/examples/pipeline.json` — tekst — push_files
- `server-ultra/reports/SERVER_ULTRA_M0_INVENTORY_2026-12-22.md` — tekst — push_files
- `server-ultra/reports/SERVER_ULTRA_M0_SYMBOL_INDEX_2026-12-23.md` — tekst — push_files
- `server-ultra/reports/adaptive-polling-storage-verification.txt` — tekst — push_files
- `server-ultra/reports/compute-v5.4b-storage06-verification.txt` — tekst — push_files
- `server-ultra/reports/docker-qualification-2026-12-10.md` — tekst — push_files
- `server-ultra/reports/e16-e18-verification.txt` — tekst — push_files
- `server-ultra/reports/e19-verification.txt` — tekst — push_files
- `server-ultra/reports/e19b-verification.txt` — tekst — push_files
- `server-ultra/reports/e20a-verification.txt` — tekst — push_files
- `server-ultra/reports/e20b-quorum-verification.txt` — tekst — push_files
- `server-ultra/reports/e21a-verification.txt` — tekst — push_files
- `server-ultra/reports/e21b-tenant-verification.txt` — tekst — push_files
- `server-ultra/reports/e22a-verification.txt` — tekst — push_files
- `server-ultra/reports/e22b-simulation-verification.txt` — tekst — push_files
- `server-ultra/reports/evolution-11-verification.txt` — tekst — push_files
- `server-ultra/reports/export-policy-verification.txt` — tekst — push_files
- `server-ultra/reports/green-mobile.txt` — tekst — push_files
- `server-ultra/reports/ha-storage-hardening-verification.txt` — tekst — push_files
- `server-ultra/reports/phaseshift_benchmark.json` — tekst — push_files
- `server-ultra/reports/red.txt` — tekst — push_files
- `server-ultra/reports/release-pin-verification.txt` — tekst — push_files
- `server-ultra/reports/replication-gc-plan-verification.txt` — tekst — push_files
- `server-ultra/reports/replication-mtls-fencing-implementation-review.txt` — tekst — push_files
- `server-ultra/reports/replication-receipts-verification.txt` — tekst — push_files
- `server-ultra/reports/replication-repair-verification.txt` — tekst — push_files
- `server-ultra/reports/replication-worker-implementation-review.txt` — tekst — push_files
- `server-ultra/reports/unittest.txt` — tekst — push_files
- `server-ultra/reports/verification.json` — tekst — push_files
- `server-ultra/reports/verification.txt` — tekst — push_files
- `server-ultra/requirements-hcp-spectral.txt` — tekst — push_files
- `server-ultra/requirements-universal-brain.txt` — tekst — push_files
- `server-ultra/requirements.txt` — tekst — push_files
- `server-ultra/samples/xor-neural.onnx` — BINARNY — osobny kanał (nie push_files)
- `server-ultra/scripts/import_bundle.py` — tekst — push_files
- `server-ultra/termux/benchmark_cpu.sh` — tekst — push_files
- `server-ultra/termux/build_llama.sh` — tekst — push_files
- `server-ultra/termux/device_model_probe.py` — tekst — push_files
- `server-ultra/termux/device_smoke.sh` — tekst — push_files
- `server-ultra/termux/install-termux.sh` — tekst — push_files
- `server-ultra/termux/mobile_backup.py` — tekst — push_files
- `server-ultra/termux/mobile_ftps.py` — tekst — push_files
- `server-ultra/termux/mobile_qualify.py` — tekst — push_files
- `server-ultra/termux/mobile_smb.py` — tekst — push_files
- `server-ultra/termux/model_inventory.py` — tekst — push_files
- `server-ultra/termux/node_guard.py` — tekst — push_files
- `server-ultra/termux/offload.py` — tekst — push_files
- `server-ultra/termux/omega_node.py` — tekst — push_files
- `server-ultra/termux/resource_arbiter.py` — tekst — push_files
- `server-ultra/tests/test_adaptive_scheduler.py` — tekst — push_files
- `server-ultra/tests/test_artifacts.py` — tekst — push_files
- `server-ultra/tests/test_atlas_audit.py` — tekst — push_files
- `server-ultra/tests/test_atlas_cli.py` — tekst — push_files
- `server-ultra/tests/test_atlas_merkle.py` — tekst — push_files
- `server-ultra/tests/test_atlas_planner.py` — tekst — push_files
- `server-ultra/tests/test_atlas_remote.py` — tekst — push_files
- `server-ultra/tests/test_atlas_runner.py` — tekst — push_files
- `server-ultra/tests/test_authority_checkpoint.py` — tekst — push_files
- `server-ultra/tests/test_authority_tls.py` — tekst — push_files
- `server-ultra/tests/test_backup.py` — tekst — push_files
- `server-ultra/tests/test_backup_crash_guard.py` — tekst — push_files
- `server-ultra/tests/test_bulk.py` — tekst — push_files
- `server-ultra/tests/test_capacity_fabric.py` — tekst — push_files
- `server-ultra/tests/test_capctl.py` — tekst — push_files
- `server-ultra/tests/test_device_model_probe.py` — tekst — push_files
- `server-ultra/tests/test_dint_calibration.py` — tekst — push_files
- `server-ultra/tests/test_dint_calibration_cli.py` — tekst — push_files
- `server-ultra/tests/test_dint_calibration_v2.py` — tekst — push_files
- `server-ultra/tests/test_dint_routing.py` — tekst — push_files
- `server-ultra/tests/test_dispatch.py` — tekst — push_files
- `server-ultra/tests/test_distributed_authority.py` — tekst — push_files
- `server-ultra/tests/test_docker_artifacts.py` — tekst — push_files
- `server-ultra/tests/test_docker_runtime_simulation.py` — tekst — push_files
- `server-ultra/tests/test_e14_cli_roundtrip.py` — tekst — push_files
- `server-ultra/tests/test_e14_manifest_hardening.py` — tekst — push_files
- `server-ultra/tests/test_edge_e17.py` — tekst — push_files
- `server-ultra/tests/test_egress_gate.py` — tekst — push_files
- `server-ultra/tests/test_erasure_archive.py` — tekst — push_files
- `server-ultra/tests/test_erasure_bench.py` — tekst — push_files
- `server-ultra/tests/test_erasure_code.py` — tekst — push_files
- `server-ultra/tests/test_erasure_operational.py` — tekst — push_files
- `server-ultra/tests/test_export_policy.py` — tekst — push_files
- `server-ultra/tests/test_fabric_cache_integration.py` — tekst — push_files
- `server-ultra/tests/test_failover.py` — tekst — push_files
- `server-ultra/tests/test_gate_execution.py` — tekst — push_files
- `server-ultra/tests/test_gpu_fabric.py` — tekst — push_files
- `server-ultra/tests/test_ha_authority.py` — tekst — push_files
- `server-ultra/tests/test_ha_recovery.py` — tekst — push_files
- `server-ultra/tests/test_ha_storage_hardening.py` — tekst — push_files
- `server-ultra/tests/test_hcp_artifacts.py` — tekst — push_files
- `server-ultra/tests/test_hcp_connectome.py` — tekst — push_files
- `server-ultra/tests/test_hcp_connectome_cli.py` — tekst — push_files
- `server-ultra/tests/test_hcp_pipeline_cli.py` — tekst — push_files
- `server-ultra/tests/test_hcp_spectral.py` — tekst — push_files
- `server-ultra/tests/test_locality_cli_e19.py` — tekst — push_files
- `server-ultra/tests/test_locality_e19.py` — tekst — push_files
- `server-ultra/tests/test_mesh.py` — tekst — push_files
- `server-ultra/tests/test_mobile.py` — tekst — push_files
- `server-ultra/tests/test_mobile_backup.py` — tekst — push_files
- `server-ultra/tests/test_mobile_ftps.py` — tekst — push_files
- `server-ultra/tests/test_mobile_full_profile_simulation.py` — tekst — push_files
- `server-ultra/tests/test_mobile_install_start.py` — tekst — push_files
- `server-ultra/tests/test_mobile_qualify.py` — tekst — push_files
- `server-ultra/tests/test_mobile_readiness.py` — tekst — push_files
- `server-ultra/tests/test_mobile_shared_data.py` — tekst — push_files
- `server-ultra/tests/test_mobile_shared_supervisor.py` — tekst — push_files
- `server-ultra/tests/test_mobile_smb.py` — tekst — push_files
- `server-ultra/tests/test_mobile_stack.py` — tekst — push_files
- `server-ultra/tests/test_mobile_supervisor.py` — tekst — push_files
- `server-ultra/tests/test_modality_contract_cli.py` — tekst — push_files
- `server-ultra/tests/test_modality_contracts.py` — tekst — push_files
- `server-ultra/tests/test_multimodal.py` — tekst — push_files
- `server-ultra/tests/test_multimodal_integration.py` — tekst — push_files
- `server-ultra/tests/test_namespace_e16.py` — tekst — push_files
- `server-ultra/tests/test_neuro_model.py` — tekst — push_files
- `server-ultra/tests/test_node_guard.py` — tekst — push_files
- `server-ultra/tests/test_node_guard_supervisor.py` — tekst — push_files
- `server-ultra/tests/test_oci_runtime_preflight.py` — tekst — push_files
- `server-ultra/tests/test_offload.py` — tekst — push_files
- `server-ultra/tests/test_operational_cli.py` — tekst — push_files
- `server-ultra/tests/test_package_release_pin.py` — tekst — push_files
- `server-ultra/tests/test_phase_cli.py` — tekst — push_files
- `server-ultra/tests/test_phase_properties.py` — tekst — push_files
- `server-ultra/tests/test_phasebench.py` — tekst — push_files
- `server-ultra/tests/test_phasechat.py` — tekst — push_files
- `server-ultra/tests/test_phaseexec_cli.py` — tekst — push_files
- `server-ultra/tests/test_phaselease.py` — tekst — push_files
- `server-ultra/tests/test_phaseshift.py` — tekst — push_files
- `server-ultra/tests/test_pooled_archive.py` — tekst — push_files
- `server-ultra/tests/test_provider_enrollment_gate.py` — tekst — push_files
- `server-ultra/tests/test_provider_registry.py` — tekst — push_files
- `server-ultra/tests/test_quorum_simulation.py` — tekst — push_files
- `server-ultra/tests/test_quota_ledger.py` — tekst — push_files
- `server-ultra/tests/test_ransomware_recovery.py` — tekst — push_files
- `server-ultra/tests/test_recovery.py` — tekst — push_files
- `server-ultra/tests/test_recovery_lease.py` — tekst — push_files
- `server-ultra/tests/test_release_fingerprint.py` — tekst — push_files
- `server-ultra/tests/test_remote_fabric.py` — tekst — push_files
- `server-ultra/tests/test_replica_gateway.py` — tekst — push_files
- `server-ultra/tests/test_replica_preference.py` — tekst — push_files
- `server-ultra/tests/test_replicactl_receipts.py` — tekst — push_files
- `server-ultra/tests/test_replication.py` — tekst — push_files
- `server-ultra/tests/test_replication_gc_cli.py` — tekst — push_files
- `server-ultra/tests/test_replication_gc_plan.py` — tekst — push_files
- `server-ultra/tests/test_replication_mesh.py` — tekst — push_files
- `server-ultra/tests/test_replication_queue.py` — tekst — push_files
- `server-ultra/tests/test_replication_rclone_faults.py` — tekst — push_files
- `server-ultra/tests/test_replication_receipts.py` — tekst — push_files
- `server-ultra/tests/test_replication_worker.py` — tekst — push_files
- `server-ultra/tests/test_repository_inventory.py` — tekst — push_files
- `server-ultra/tests/test_restore_integration.py` — tekst — push_files
- `server-ultra/tests/test_retry_policy.py` — tekst — push_files
- `server-ultra/tests/test_runtime_admission.py` — tekst — push_files
- `server-ultra/tests/test_runtime_gate.py` — tekst — push_files
- `server-ultra/tests/test_scheduler.py` — tekst — push_files
- `server-ultra/tests/test_secure_fabric.py` — tekst — push_files
- `server-ultra/tests/test_security_invariants.py` — tekst — push_files
- `server-ultra/tests/test_server_ultra.py` — tekst — push_files
- `server-ultra/tests/test_smb.py` — tekst — push_files
- `server-ultra/tests/test_smb_channel_sim.py` — tekst — push_files
- `server-ultra/tests/test_smb_limits.py` — tekst — push_files
- `server-ultra/tests/test_smb_qualification.py` — tekst — push_files
- `server-ultra/tests/test_smb_start.py` — tekst — push_files
- `server-ultra/tests/test_snapshot.py` — tekst — push_files
- `server-ultra/tests/test_static.py` — tekst — push_files
- `server-ultra/tests/test_storage_cache.py` — tekst — push_files
- `server-ultra/tests/test_storage_fabric.py` — tekst — push_files
- `server-ultra/tests/test_storage_recovery.py` — tekst — push_files
- `server-ultra/tests/test_storage_snapshot.py` — tekst — push_files
- `server-ultra/tests/test_super_brain.py` — tekst — push_files
- `server-ultra/tests/test_super_brain_cli.py` — tekst — push_files
- `server-ultra/tests/test_supervised_execution.py` — tekst — push_files
- `server-ultra/tests/test_v1.py` — tekst — push_files
- `server-ultra/tests/test_v2.py` — tekst — push_files
- `server-ultra/tests/test_verify_release_gate.py` — tekst — push_files
- `server-ultra/tests/test_virtual_model_e18.py` — tekst — push_files
- `server-ultra/tests/test_workload_opt.py` — tekst — push_files
- `server-ultra/tools/atlasctl.py` — tekst — push_files
- `server-ultra/tools/atomic_publish.py` — tekst — push_files
- `server-ultra/tools/bench_erasure.py` — tekst — push_files
- `server-ultra/tools/capctl.py` — tekst — push_files
- `server-ultra/tools/casctl.py` — tekst — push_files
- `server-ultra/tools/docker_runtime_sim.py` — tekst — push_files
- `server-ultra/tools/doctor.py` — tekst — push_files
- `server-ultra/tools/llama_job.py` — tekst — push_files
- `server-ultra/tools/multictl.py` — tekst — push_files
- `server-ultra/tools/multimodal_job.py` — tekst — push_files
- `server-ultra/tools/oci_runtime_preflight.py` — tekst — push_files
- `server-ultra/tools/package.py` — tekst — push_files
- `server-ultra/tools/phasebench.py` — tekst — push_files
- `server-ultra/tools/phasechat.py` — tekst — push_files
- `server-ultra/tools/phasectl.py` — tekst — push_files
- `server-ultra/tools/phaseexec.py` — tekst — push_files
- `server-ultra/tools/release_fingerprint.py` — tekst — push_files
- `server-ultra/tools/replicactl.py` — tekst — push_files
- `server-ultra/tools/repository_inventory.py` — tekst — push_files
- `server-ultra/tools/smb_qualification.py` — tekst — push_files
- `server-ultra/tools/smb_start.py` — tekst — push_files
- `server-ultra/tools/smbctl.py` — tekst — push_files
- `server-ultra/tools/snapshot_manifest.py` — tekst — push_files
- `server-ultra/tools/verify.py` — tekst — push_files
- `server-ultra/tools/verify.sh` — tekst — push_files
- `server-ultra/tools/verify_replication_v47.sh` — tekst — push_files
- `server-ultra/vps/.dockerignore` — tekst — push_files
- `server-ultra/vps/compose.smb.yaml` — tekst — push_files
- `server-ultra/vps/compose.yaml` — tekst — push_files
- `server-ultra/vps/ftps/Dockerfile` — tekst — push_files
- `server-ultra/vps/ftps/entrypoint.sh` — tekst — push_files
- `server-ultra/vps/ftps/proftpd.conf.template` — tekst — push_files
- `server-ultra/vps/init.sh` — tekst — push_files
- `server-ultra/vps/media/Dockerfile` — tekst — push_files
- `server-ultra/vps/media_worker.py` — tekst — push_files
- `server-ultra/vps/sftp/Dockerfile` — tekst — push_files
- `server-ultra/vps/sftp/entrypoint.sh` — tekst — push_files
- `server-ultra/vps/sftp/sshd_config` — tekst — push_files
- `server-ultra/vps/smb/Dockerfile` — tekst — push_files
- `server-ultra/vps/smb/entrypoint.sh` — tekst — push_files
- `server-ultra/vps/smb/limits.py` — tekst — push_files
- `server-ultra/vps/smb/smb.conf` — tekst — push_files

### Punkt 42 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/RoyalParty.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/RoyalPartyTest.kt` — tekst — push_files

### Punkt 43 — 5 plików

- `app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/PanelSessionCodec.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/PanelSessionCodecTest.kt` — tekst — push_files

### Punkt 44 — 7 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/CardTranslations.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/CardTranslationsTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 45 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/BoundaryMap.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/BoundaryMapTest.kt` — tekst — push_files

### Punkt 46 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/FiveSenses.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/FiveSensesTest.kt` — tekst — push_files

### Punkt 47 — 7 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/DateCoupons.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/DateCouponsTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 48 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/CatalogTranslations.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/CatalogTranslationsTest.kt` — tekst — push_files

### Punkt 49 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/BoundaryFilter.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/BoundaryFilterTest.kt` — tekst — push_files

### Punkt 50 — 7 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/GratitudeJournal.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/GratitudeJournalTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 51 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineSession.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineSessionTest.kt` — tekst — push_files

### Punkt 52 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/QuickEvening.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/QuickEveningTest.kt` — tekst — push_files

### Punkt 53 — 7 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/EveningSummary.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/EveningSummaryTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 54 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/QuickActionGate.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/QuickActionGateTest.kt` — tekst — push_files

### Punkt 55 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/EngineInvariants.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/EngineInvariantsTest.kt` — tekst — push_files

### Punkt 56 — 8 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/GameLibrary.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/GameLibraryTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/MARKET_NOTES.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 57 — 4 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/PanelSessionCodec.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/PanelSessionCodecTest.kt` — tekst — push_files

### Punkt 58 — 7 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/EveningSummary.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/PanelTranslations.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/QuickEvening.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/PanelTranslationsTest.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/ui/GameStringsTest.kt` — tekst — push_files

### Punkt 59 — 3 plików

- `app/src/test/java/pl/mojealterego/gradlapar/ui/GameViewModelTest.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 60 — 6 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files

### Punkt 61 — 10 plików

- `CHANGELOG.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/STORE_ASSETS.md` — tekst — push_files
- `store-assets/feature-graphic-1024x500.png` — NIE ZAPISYWAĆ (zastąpione przez punkt 65)
- `store-assets/generate_store_assets.py` — tekst — push_files
- `store-assets/icon-512.png` — NIE ZAPISYWAĆ (zastąpione przez punkt 65)
- `store-assets/screenshot-frame-1-1080x1920.png` — NIE ZAPISYWAĆ (zastąpione przez punkt 65)
- `store-assets/screenshot-frame-2-1080x1920.png` — NIE ZAPISYWAĆ (zastąpione przez punkt 65)
- `store-assets/screenshot-frame-3-1080x1920.png` — NIE ZAPISYWAĆ (zastąpione przez punkt 65)

### Punkt 62 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/PrestigeDesign.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/PrestigeDesignTest.kt` — tekst — push_files

### Punkt 63 — 1 plików

- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files

### Punkt 64 — 9 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/DESIGN_SYSTEM.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/ROADMAP.md` — tekst — push_files
- `preview/generate_prestige_preview.py` — NIE ZAPISYWAĆ (podgląd lokalny preview/)
- `preview/prestige-ui-preview-1080x1920.png` — NIE ZAPISYWAĆ (podgląd lokalny preview/)

### Punkt 65 — 6 plików

- `store-assets/feature-graphic-1024x500.png` — BINARNY — osobny kanał (nie push_files)
- `store-assets/generate_store_assets_prestige.py` — tekst — push_files
- `store-assets/icon-512.png` — BINARNY — osobny kanał (nie push_files)
- `store-assets/screenshot-frame-1-1080x1920.png` — BINARNY — osobny kanał (nie push_files)
- `store-assets/screenshot-frame-2-1080x1920.png` — BINARNY — osobny kanał (nie push_files)
- `store-assets/screenshot-frame-3-1080x1920.png` — BINARNY — osobny kanał (nie push_files)

### Punkt 66 — 14 plików

- `app/src/main/AndroidManifest.xml` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/MainActivity.kt` — tekst — push_files
- `app/src/main/res/drawable/ic_launcher_background.xml` — tekst — push_files
- `app/src/main/res/drawable/ic_launcher_foreground.xml` — tekst — push_files
- `app/src/main/res/drawable/ic_launcher_monochrome.xml` — tekst — push_files
- `app/src/main/res/drawable/splash_background.xml` — tekst — push_files
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — tekst — push_files
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` — tekst — push_files
- `app/src/main/res/values-v31/themes.xml` — tekst — push_files
- `app/src/main/res/values/colors.xml` — tekst — push_files
- `app/src/main/res/values/strings.xml` — tekst — push_files
- `app/src/main/res/values/themes.xml` — tekst — push_files
- `preview/generate_launcher_preview.py` — NIE ZAPISYWAĆ (podgląd lokalny preview/)
- `preview/launcher-splash-preview.png` — NIE ZAPISYWAĆ (podgląd lokalny preview/)

### Punkt 67 — 6 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/DESIGN_SYSTEM.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/STORE_ASSETS.md` — tekst — push_files

### Punkt 68 — 5 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/PUSH_AUDIT.md` — tekst — push_files

### Punkt 69 — 3 plików

- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/ui/GameStringsTest.kt` — tekst — push_files

### Punkt 70 — 6 plików

- `app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/Onboarding.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/OnboardingTest.kt` — tekst — push_files

### Punkt 71 — 5 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/PUSH_AUDIT.md` — tekst — push_files

### Punkt 72 — 6 plików

- `app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/CoupleProfile.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/CoupleProfileTest.kt` — tekst — push_files

### Punkt 73 — 4 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/EveningHistory.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/EveningHistoryTest.kt` — tekst — push_files

### Punkt 74 — 4 plików

- `app/src/main/java/pl/mojealterego/gradlapar/domain/SummaryExport.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/SummaryExportTest.kt` — tekst — push_files

### Punkt 75 — 5 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/AAA_CHECKLIST.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/PUSH_AUDIT.md` — tekst — push_files

### Punkt 76 — 12 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/GameHistoryCodec.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/PrestigeDesign.kt` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/domain/RummyGame.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/EveningHistoryTest.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineProtocolTest.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/domain/PrestigeDesignTest.kt` — tekst — push_files
- `app/src/test/java/pl/mojealterego/gradlapar/ui/GameStringsTest.kt` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/PUSH_AUDIT.md` — tekst — push_files
- `docs/TEST_RUN.md` — tekst — push_files

### Punkt 77 — 7 plików

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `app/build.gradle.kts` — tekst — push_files
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt` — tekst — push_files
- `docs/APK_BUILD.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/PUSH_AUDIT.md` — tekst — push_files

### Punkt 78 — 4 plików (ten audyt + docs kumulatywne)

- `CHANGELOG.md` — tekst — push_files
- `README.md` — tekst — push_files
- `docs/FINAL_PACKAGE.md` — tekst — push_files
- `docs/PUSH_AUDIT.md` — tekst — push_files

## Podsumowanie

- Do zapisu tekstem (push_files): 725 plików (721 z punktów 1–77 + 4 z punktu 78).
- Binaria osobnym kanałem: 6 plików (1 ONNX punktu 41 + 5 PNG punktu 65).
- Wyłączone z zapisu: 13 plików (punkt 39: 4, PNG punktu 61: 5, preview/ punktów 64 i 66: 4).
- Razem do zapisu: 731 plików w kolejności 1→78 bez punktu 39.
- Nadal nic nie jest na main; zapis 1→78 czeka na potwierdzenie „zmienione" (Contents: write).
