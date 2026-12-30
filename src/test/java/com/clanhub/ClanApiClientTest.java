package com.clanhub;

import com.clanhub.ClanModels.BingoSubmitPayload;
import com.clanhub.ClanModels.BossProgressPayload;
import com.clanhub.ClanModels.SkillProgressPayload;
import com.google.gson.Gson;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.runelite.client.config.ConfigItem;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Assert;
import org.junit.Test;

public class ClanApiClientTest
{
    private static final String EXPECTED_USER_AGENT =
        "Rent-Free-Clan-Hub (+https://github.com/CreepyJoey/rent-free-clan-hub-plugin)";

    @Test
    public void testAllRequestsIncludeStaticUserAgentWithoutRsnOrTokens() throws Exception
    {
        List<Request> captured = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch latch = new CountDownLatch(5);

        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(chain ->
            {
                Request req = chain.request();
                captured.add(req);
                return new Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(ResponseBody.create(MediaType.parse("application/json"), "{}"))
                    .build();
            })
            .build();

        ClanHubConfig config = new ClanHubConfig()
        {
            @Override
            public boolean enableSync()
            {
                return true;
            }

            @Override
            public String serverUrl()
            {
                return "https://clan.example.com";
            }

            @Override
            public String clanApiKey()
            {
                return "super-secret-token";
            }
        };

        ClanApiClient api = new ClanApiClient(client, new Gson(), config);
        api.fetchHub("SecretRsn", res -> latch.countDown(), err -> latch.countDown());
        api.fetchBingoBoard(res -> latch.countDown(), err -> latch.countDown());
        api.postSkillProgress(new SkillProgressPayload("SecretRsn", "Woodcutting", 1000L), res -> latch.countDown(), err -> latch.countDown());
        api.postBossProgress(new BossProgressPayload("SecretRsn", "Cerberus", 50, 1), res -> latch.countDown(), err -> latch.countDown());
        api.submitBingoProof(new BingoSubmitPayload(1, 1, "SecretRsn", "https://img.test/p.png", "notes"), res -> latch.countDown(), err -> latch.countDown());

        Assert.assertTrue("Timed out waiting for async HTTP requests", latch.await(5, TimeUnit.SECONDS));
        Assert.assertEquals(5, captured.size());

        for (Request req : captured)
        {
            String ua = req.header("User-Agent");
            Assert.assertEquals(EXPECTED_USER_AGENT, ua);
            Assert.assertFalse(ua.contains("SecretRsn"));
            Assert.assertFalse(ua.contains("super-secret-token"));
        }
    }

    @Test
    public void testNetworkingWarningListsIpAddress() throws Exception
    {
        Method enableSync = ClanHubConfig.class.getMethod("enableSync");
        ConfigItem annotation = enableSync.getAnnotation(ConfigItem.class);
        Assert.assertNotNull(annotation);

        String warning = annotation.warning();
        Assert.assertTrue(warning.contains("IP address"));
        Assert.assertTrue(warning.contains("RuneScape username"));
        Assert.assertTrue(warning.contains("Skill of the Week XP"));
        Assert.assertTrue(warning.contains("Boss of the Week KC"));
    }
}
