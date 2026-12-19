package com.example

import com.example.webview.AutoConfig
import com.example.webview.GameAutoPilot
import com.example.webview.GameScriptInjector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V622PortedFeaturesTest {

    @Test
    fun patchGameScriptSource_appliesTargetPriorityTowerKiteAndBuffBridgeCleanly() {
        val sampleGameJs = """
            function oD() {
              const A = l.P,
                n = _1().filter(target => !(typeof arenaSimulator !== "undefined" && arenaSimulator?.isHidden?.(target)));
              if (!n.length) return 0.3;
            }
            function Qs(A) {
              if (A && (A.sat || A.satG)) return !0;
              return !1;
            }
            function iD(A) {
              let a = A,
                i = !1;
              if (n && o.mode === "quest" && typeof Qs == "function") {
                ((a = w.length ? u.concat(w) : u), (i = !0));
              }
            }
            var jd = () => (o.tgtPri === "near" ? "near" : o.tgtPri || o.bossFirst ? "hk" : "near");
            var jD = {
              hk: (s) => (s.goldBoss ? 2 : s.cls === "boss" ? 1 : 0),
              near: () => 0
            };
            var rD = function () { return 0; };
            function tickCombat(A) {
              !(l.stunT > 0) && !actorActionLocked(v) &&
                !(hA() && !l.manTgt) &&
                (l.atkT <= 0 && (l.atkT = oD()))));
            }
        """.trimIndent()

        val patched = GameScriptInjector.patchGameScriptSource(sampleGameJs)

        // 1. Sat Thu exclusion & target priority
        assertTrue(patched.contains("var __vlmIsSatThu"))
        assertTrue(patched.contains("var __vlmDoingSatThu"))
        assertTrue(patched.contains("if (l.moveTo && !__vlmDoingSatThu() && __vlmIsSatThu(l.moveTo)) l.moveTo = null;"))
        assertTrue(patched.contains("if (A && (A.sat || A.satG)) return __vlmDoingSatThu();"))
        assertTrue(patched.contains("window.__VLM_TARGET_PRIO__ === \"quest\""))
        assertTrue(patched.contains("boss3tier: (s) => (s.goldBoss ? 3 : s.cls === \"boss\" ? 2 : s.cls === \"elite\" ? 1 : 0)"))

        // 2. Tower kite & wall/corner avoidance + proper JS $1 / $5 escaping
        assertTrue(patched.contains("window.__VLM_GAME_PATCHED__ = true;"))
        assertTrue(patched.contains("window.__VLM_TOWER_KITE_NATIVE__ = true;"))
        assertTrue(patched.contains("var __vlmGetTowerCorners = function ()"))
        assertTrue(patched.contains("var __vlmIsSafeTowerPos = function (x, y)"))
        assertTrue(patched.contains("var __vlmTowerKiteStep = function (dt)"))
        assertTrue(patched.contains("if ($1() || hA() || actorActionLocked(v)) return;"))
        assertTrue(patched.contains("if (typeof $5 === \"function\" && !$5(v.x, v.y, tx, ty)) continue;"))
        assertTrue(patched.contains("__vlmTowerKiteStep(A);"))
        assertTrue(patched.contains("/^hộ vệ\\s*·/i"))

        // 3. Buff bridge
        assertTrue(patched.contains("window.__VLM_GAME_BUFFS__"))
        assertTrue(patched.contains("useBuffBottle: function (itemKey)"))
        assertTrue(patched.contains("buyAndUseFromKtc: async function (itemKey, reqQty)"))
        assertTrue(patched.contains("inCombatInstance"))
        assertTrue(patched.contains("inWb"))
        assertTrue(patched.contains("wbElapsed"))
        assertTrue(patched.contains("wbLimit"))
        assertTrue(patched.contains("exitTowerForWb"))
    }

    @Test
    fun adjustViewportScript_includesBaseLayoutFixCss() {
        val script = GameScriptInjector.buildAdjustViewportScript()
        assertTrue(script.contains("__vlm_base_layout_fix_css"))
        assertTrue(script.contains("body.u20 #panel"))
        assertTrue(script.contains("body.u2m #tabs button"))
        assertTrue(script.contains("body #modal .mbox"))
        assertTrue(script.contains("body #panel .u2quest"))
    }

    @Test
    fun gamePatchFlagsScript_normalizesAllOptions() {
        val s1 = GameScriptInjector.buildGamePatchFlagsScript("boss", "melee", "MELEE")
        assertTrue(s1.contains("window.__VLM_TARGET_PRIO__ = 'boss';"))
        assertTrue(s1.contains("window.__VLM_TOWER_KITE__ = 'melee';"))
        assertTrue(s1.contains("window.__VLM_COMBAT_RANGE__ = 'MELEE';"))

        val sCorner = GameScriptInjector.buildGamePatchFlagsScript("near", "corner", "CORNER")
        assertTrue(sCorner.contains("window.__VLM_TOWER_KITE__ = 'corner';"))
        assertTrue(sCorner.contains("window.__VLM_COMBAT_RANGE__ = 'CORNER';"))

        val s2 = GameScriptInjector.buildGamePatchFlagsScript("invalid", "unknown", "other")
        assertTrue(s2.contains("window.__VLM_TARGET_PRIO__ = 'near';"))
        assertTrue(s2.contains("window.__VLM_TOWER_KITE__ = 'auto';"))
        assertTrue(s2.contains("window.__VLM_COMBAT_RANGE__ = 'RANGED';"))
    }

    @Test
    fun autoConfig_serializesNewFieldsAndSupportsSkill150() {
        val cfg = AutoConfig(
            on = true,
            thapNeDon = true,
            thapAfterMode = AutoConfig.THAP_MODE_ORBIT,
            thapNeDonStyle = AutoConfig.ORBIT_AUTO,
            thapMainSkill = "dai luc kim cang chuong",
            targetPriority = "boss",
            antiLagCorner = false,
            antiLagDelaySec = 99,
            ttlBuyQty = 150,
            tt2BuyQty = 0,
            qhtBuyQty = 25,
            farmMap = AutoConfig.FARM_MAP_AUTO_BY_LEVEL
        )
        val parsed = AutoConfig.fromJson(cfg.toJson().toString())
        assertEquals(AutoConfig.TARGET_PRIO_BOSS, parsed.targetPriority)
        assertFalse(parsed.antiLagCorner)
        assertEquals(60, parsed.antiLagDelaySec)
        assertEquals(100, parsed.ttlBuyQty)
        assertEquals(1, parsed.tt2BuyQty)
        assertEquals(25, parsed.qhtBuyQty)
        assertEquals("dai luc kim cang chuong", parsed.thapMainSkill)
        assertEquals(AutoConfig.FARM_MAP_AUTO_BY_LEVEL, parsed.farmMap)
        assertFalse(cfg.toJson().has("doiNguyenLieu"))
        assertEquals(AutoConfig.ORBIT_MELEE, parsed.resolvedOrbitCombatStyle())
        assertEquals("auto", parsed.resolvedTowerKiteMode())
        assertEquals(AutoConfig.ORBIT_MELEE, parsed.resolvedCombatRange())

        assertNotNull(AutoConfig.findMainSkill("Vi Đà Hiến Xử"))
        assertEquals(AutoConfig.ORBIT_RANGED, AutoConfig.findMainSkill("Vi Đà Hiến Xử")?.combatStyle)
        assertEquals("off", AutoConfig(thapNeDon = true, thapAfterMode = AutoConfig.THAP_MODE_NORMAL).resolvedTowerKiteMode())
        assertEquals("corner", AutoConfig(thapNeDon = true, thapAfterMode = AutoConfig.THAP_MODE_CORNER).resolvedTowerKiteMode())
        assertEquals("CORNER", AutoConfig(afterDailyEnabled = true, thap = true, afterDailyFarm = false, thapAfterMode = AutoConfig.THAP_MODE_CORNER).resolvedCombatRange())
        // Không bật Leo Tháp (dù thapAfterMode vẫn lưu ORBIT) -> không rò cờ né vòng tròn
        assertEquals(
            "off",
            AutoConfig(
                on = true,
                thapNeDon = false,
                afterDailyEnabled = true,
                afterDailyFarm = true,
                thap = false,
                thapAfterMode = AutoConfig.THAP_MODE_ORBIT
            ).resolvedTowerKiteMode()
        )
        assertTrue(AutoConfig.isAutoLevelFarmMap(AutoConfig.FARM_MAP_AUTO_BY_LEVEL))
        assertTrue(AutoConfig.isAutoLevelFarmMap("Tự đổi theo cấp"))
        assertEquals("Dược Vương Cốc", AutoConfig.resolveTrainingMapForLevel(1).name)
        assertEquals("Hoa Sơn", AutoConfig.resolveTrainingMapForLevel(15).name)
        assertEquals("Chân núi Trường Bạch", AutoConfig.resolveTrainingMapForLevel(80).name)
        assertEquals("Dương Trung động", AutoConfig.resolveTrainingMapForLevel(200).name)
    }

    @Test
    fun autoPilotScript_containsAntiLagV622BuffsAndNativeKiteDeferral() {
        val pilot = GameAutoPilot(
            scope = CoroutineScope(Dispatchers.Unconfined),
            tabCount = { 1 },
            initialConfigJsonForTab = { null },
            webViewAt = { null },
            isTabActive = { false },
            isSystemRunning = { true }
        )
        val cfgJson = AutoConfig(
            on = true,
            targetPriority = AutoConfig.TARGET_PRIO_QUEST,
            antiLagCorner = true,
            antiLagDelaySec = 15,
            ttl = true,
            ttlMua = true,
            ttlBuyQty = 5
        ).toJson().toString()
        val script = pilot.buildAutoScript(0, cfgJson, 0L, immediate = true)

        assertTrue(script.contains("ANTI_LAG_PATTERNS"))
        assertTrue(script.contains("checkAntiLagCorner"))
        assertTrue(script.contains("runAntiLagZigzag"))
        assertTrue(script.contains("checkAutoUseBuffsV622"))
        assertTrue(script.contains("window.__VLM_GAME_BUFFS__"))
        assertTrue(script.contains("window.__VLM_TOWER_KITE_NATIVE__"))
        assertTrue(script.contains("window.__vlmAssistTimer"))
        assertFalse(script.contains("doiNguyenLieuThua"))
        assertTrue(script.contains("FARM_MAP_AUTO_TOKEN"))
        assertTrue(script.contains("resolveAutoLevelMapEntry"))
        assertTrue(script.contains("u20zone"))
        assertTrue(script.contains("inBossHkWindow"))
        assertFalse(script.contains("__MAPS__"))
        assertTrue(script.contains("ctrlBtn"))
        assertTrue(script.contains("tu dieu khien"))
        assertTrue(script.contains("__VLM_GAME_ACTIONS__"))
        assertTrue(script.contains("#panel"))
        assertTrue(script.contains("u20wx"))
        assertTrue(script.contains("-99999px"))
        assertTrue(script.contains("var KNB_GIA = 1e5"))
        assertTrue(script.contains("buyKnbBatch"))
        assertTrue(script.contains("useDaTauTicketIfReady"))
        assertFalse(script.contains("data-ktc10=\"knb\""))
        assertFalse(script.contains("var dtStalled30m = !!"))
        assertTrue(script.contains("dtCanUseLdt"))
        assertTrue(script.contains("mode_finish_farm"))
        assertTrue(script.contains("st_wait_sync"))
        assertTrue(script.contains("vlmauto-106"))
        assertTrue(script.contains("__vlmManualPauseUntil"))
        assertTrue(script.contains("world-boss-native-hud"))
        assertTrue(script.contains("worldBossNotice"))
        assertTrue(script.contains("useDaTauFinishToken"))
        assertTrue(script.contains("worldBossHkPrev"))
        assertTrue(script.contains("runWithTxLock"))
        assertTrue(script.contains("worldBossHk"))
        assertTrue(script.contains("aroundActive"))
        assertTrue(script.contains("__VLM_WORLD_BOSS__"))
        assertEquals(4, com.example.model.TabLimits.HARD_MAX)
        assertTrue(script.contains("txLive.rewardBusy || txLive.pendingTx || txLive.storageFrozen"))

        val fakeGameSource = """
            var rD = function () {};
            var D_ = function (A) {};
            var jd = () => (o.tgtPri === "near" ? "near" : o.tgtPri || o.bossFirst ? "hk" : "near");
              hk: (s) => (s.goldBoss ? 2 : s.cls === "boss" ? 1 : 0),
                  !(l.stunT > 0) && !actorActionLocked(v) &&
                    !(hA() && !l.manTgt) &&
                    (l.atkT <= 0 && (l.atkT = oD()))));
        """.trimIndent()
        val patchedGame = GameScriptInjector.patchGameScriptSource(fakeGameSource)
        assertTrue(patchedGame.contains("window.__VLM_GAME_ACTIONS__"))
        assertTrue(patchedGame.contains("wbCanChallenge"))
        assertTrue(patchedGame.contains("switchMode"))
        assertTrue(patchedGame.contains("selectZone"))
        assertTrue(patchedGame.contains("setQuestHelpers"))
        assertTrue(patchedGame.contains("claimWeeklyBoss"))
        assertTrue(patchedGame.contains("challengeWeeklyBoss"))
        assertTrue(patchedGame.contains("useDaTauTicketIfReady"))
        assertTrue(patchedGame.contains("buyKtcItem"))
        assertTrue(patchedGame.contains("getKnbStatus"))
        assertTrue(patchedGame.contains("buyKnbBatch"))
        assertTrue(patchedGame.contains("dtCanUseLdt"))
        assertTrue(patchedGame.contains("dtRemaining"))
        assertTrue(patchedGame.contains("ldtUsed"))
        assertTrue(patchedGame.contains("dtClockReady"))
        assertTrue(patchedGame.contains("assassinBudgetKnown"))
        assertTrue(patchedGame.contains("dgRunsLeft"))
        assertTrue(patchedGame.contains("__vlmSetAuthMoveTarget"))
        assertTrue(patchedGame.contains("Ba(itemKey, actualQty)"))
        assertTrue(patchedGame.contains("rewardBusy"))
        assertTrue(patchedGame.contains("storageFrozen"))
        assertTrue(patchedGame.contains("aroundActive"))
        assertTrue(patchedGame.contains("rawEnemyCount"))
        assertTrue(patchedGame.contains("inWorldBossArena"))
        assertTrue(patchedGame.contains("window.__VLM_WORLD_BOSS__"))
        assertTrue(patchedGame.contains("AbortSignal.timeout(isPost ? 15000 : 12000)"))

        val crlfPatchedGame = GameScriptInjector.patchGameScriptSource(fakeGameSource.replace("\n", "\r\n"))
        assertTrue(crlfPatchedGame.contains("window.__VLM_GAME_STATE__"))
        assertTrue(crlfPatchedGame.contains("__vlmTowerKiteStep"))
        assertTrue(crlfPatchedGame.contains("window.__VLM_GAME_ACTIONS__"))

        val guard = GameScriptInjector.buildAutoCombatGuardScript()
        assertTrue(guard.contains("__vlmAutoCombatGuardInstalled"))
        assertTrue(guard.contains("#t-quest input[type=\"checkbox\"]"))
        assertTrue(guard.contains("ctrlBtn"))
        assertTrue(guard.contains("scheduleAutoRestoreIfDropped"))

        val desync = GameScriptInjector.buildDesyncWatchdogScript(2)
        assertTrue(desync.contains("var tabIdx = 2;"))
        assertTrue(desync.contains("chua dong bo"))
        assertTrue(desync.contains("onSyncDesyncRecoveryNeeded"))
        assertTrue(desync.contains("enemyCount"))
        assertTrue(desync.contains("posX"))
        assertTrue(desync.contains("IN_WEEKLY_BOSS"))

        val watchdog = GameScriptInjector.buildPeriodicWatchdogAndScanScript(1)
        assertTrue(watchdog.contains("onSyncDesyncRecoveryNeeded"))
        assertTrue(watchdog.contains("__vlmAutoCombatGuardInstalled"))
        assertTrue(watchdog.contains("sessionEndedNotice"))
        assertTrue(watchdog.contains("equipmentRecoveryNotice"))
        assertTrue(watchdog.contains("Đăng nhập lại"))
        assertTrue(watchdog.contains("lưu bản gốc và khôi phục trang bị"))
        assertTrue(watchdog.contains("__vlm_equip_recover_win_start"))
        assertTrue(watchdog.contains("localRewardRetry"))
        assertTrue(watchdog.contains("localEquipmentSourceActive"))
        assertTrue(watchdog.contains("REWARD_BLOCKER_DEADLOCK_RELOAD"))
        assertTrue(watchdog.contains("REWARD_BLOCKER_RELOAD_TIMEOUT"))
        assertTrue(watchdog.contains("REWARD_BLOCKER_MAXED"))
        assertTrue(watchdog.contains("__vlm_rw_reload_cnt"))
        assertTrue(watchdog.contains("90000"))

        val autoLogin = GameScriptInjector.buildAutoLoginStepScript(0, "user", "pass", 0)
        assertTrue(autoLogin.contains("__vlmIsReallyInGame"))
        assertTrue(autoLogin.contains("Võ Lâm Idle"))
        assertTrue(autoLogin.contains("localGameLoading"))
        assertTrue(autoLogin.contains("sessionEndedNotice"))
        assertTrue(autoLogin.contains("equipmentRecoveryNotice"))

        val clearScript = GameScriptInjector.buildClearStorageScript()
        assertTrue(clearScript.contains("localStorage.clear"))
        assertTrue(clearScript.contains("sessionStorage.clear"))
        assertTrue(clearScript.contains("volam-sqlite-outbox"))
        assertTrue(clearScript.contains("indexedDB.databases"))
        assertTrue(clearScript.contains("caches.keys"))
        assertTrue(clearScript.contains("serviceWorker"))

        val fpsScript = GameScriptInjector.buildFpsLimiterScript(30, false)
        assertTrue(fpsScript.contains("__VLM_MASK_NATIVE__"))
        assertTrue(fpsScript.contains("RTCPeerConnection"))

        val patchedCode = GameScriptInjector.patchGameScriptSource(
            "  prepare: async function () {\n    if (!window.localGameLoading) return;\n    await window.localGameLoading.preload(this);\n    window.localGameLoading.finish();\n  },\n  collect: function () {\n    const urls = new Set(Object.keys(of));\n"
        )
        assertTrue(patchedCode.contains("if (window.__VLM_SKIP_DRAW__) { window.localGameLoading.finish(); return; }"))
        assertTrue(patchedCode.contains("if (window.__VLM_SKIP_DRAW__) return [];"))
        assertTrue(patchedCode.contains("typeof T4 === \"number\""))
        assertTrue(patchedCode.contains("const serverAuth = typeof localEquipmentSourceActive === \"function\" && localEquipmentSourceActive();"))
    }
}
