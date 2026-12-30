package com.clanhub;

import com.clanhub.ClanModels.BingoBoardResponse;
import com.clanhub.ClanModels.BingoSubmitPayload;
import com.clanhub.ClanModels.BingoSubmitResponse;
import com.clanhub.ClanModels.BossProgressPayload;
import com.clanhub.ClanModels.ClanHubResponse;
import com.clanhub.ClanModels.ProgressUpdateResponse;
import com.clanhub.ClanModels.SkillProgressPayload;
import com.google.gson.Gson;
import java.io.IOException;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

@Slf4j
@Singleton
public class ClanApiClient
{
    public static final String USER_AGENT =
        "Rent-Free-Clan-Hub (+https://github.com/CreepyJoey/rent-free-clan-hub-plugin)";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient okHttpClient;
    private final Gson gson;
    private final ClanHubConfig config;

    @Inject
    public ClanApiClient(OkHttpClient okHttpClient, Gson gson, ClanHubConfig config)
    {
        this.okHttpClient = okHttpClient;
        this.gson = gson;
        this.config = config;
    }

    public void fetchHub(String rsn, Consumer<ClanHubResponse> onSuccess, Consumer<String> onError)
    {
        HttpUrl base = parseBaseUrl();
        if (base == null)
        {
            onError.accept("Invalid Clan Server URL in plugin settings.");
            return;
        }

        HttpUrl.Builder urlBuilder = base.newBuilder().addPathSegments("api/v1/hub");
        if (rsn != null && !rsn.isBlank())
        {
            urlBuilder.addQueryParameter("rsn", rsn.trim());
        }

        Request req = newRequestBuilder(urlBuilder.build())
            .get()
            .build();

        enqueueJson(req, ClanHubResponse.class, onSuccess, onError);
    }

    public void postSkillProgress(
        SkillProgressPayload payload,
        Consumer<ProgressUpdateResponse> onSuccess,
        Consumer<String> onError
    )
    {
        postJson("api/v1/progress/skill", payload, ProgressUpdateResponse.class, onSuccess, onError);
    }

    public void postBossProgress(
        BossProgressPayload payload,
        Consumer<ProgressUpdateResponse> onSuccess,
        Consumer<String> onError
    )
    {
        postJson("api/v1/progress/boss", payload, ProgressUpdateResponse.class, onSuccess, onError);
    }

    public void fetchBingoBoard(Consumer<BingoBoardResponse> onSuccess, Consumer<String> onError)
    {
        HttpUrl base = parseBaseUrl();
        if (base == null)
        {
            onError.accept("Invalid Clan Server URL in plugin settings.");
            return;
        }
        HttpUrl url = base.newBuilder().addPathSegments("api/v1/bingo").build();
        Request req = newRequestBuilder(url).get().build();
        enqueueJson(req, BingoBoardResponse.class, onSuccess, onError);
    }

    public void submitBingoProof(
        BingoSubmitPayload payload,
        Consumer<BingoSubmitResponse> onSuccess,
        Consumer<String> onError
    )
    {
        postJson("api/v1/bingo/submit", payload, BingoSubmitResponse.class, onSuccess, onError);
    }

    private <T> void postJson(
        String pathSegments,
        Object payload,
        Class<T> responseType,
        Consumer<T> onSuccess,
        Consumer<String> onError
    )
    {
        HttpUrl base = parseBaseUrl();
        if (base == null)
        {
            onError.accept("Invalid Clan Server URL in plugin settings.");
            return;
        }

        HttpUrl url = base.newBuilder().addPathSegments(pathSegments).build();
        RequestBody body = RequestBody.create(JSON_MEDIA_TYPE, gson.toJson(payload));
        Request req = newRequestBuilder(url).post(body).build();
        enqueueJson(req, responseType, onSuccess, onError);
    }

    private HttpUrl parseBaseUrl()
    {
        String raw = config.serverUrl();
        if (raw == null || raw.isBlank())
        {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.endsWith("/"))
        {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return HttpUrl.parse(trimmed);
    }

    private Request.Builder newRequestBuilder(HttpUrl url)
    {
        Request.Builder builder = new Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT);
        String apiKey = config.clanApiKey();
        if (apiKey != null && !apiKey.isBlank())
        {
            builder.header("X-Clan-Key", apiKey.trim());
        }
        return builder;
    }

    private <T> void enqueueJson(
        Request request,
        Class<T> responseType,
        Consumer<T> onSuccess,
        Consumer<String> onError
    )
    {
        okHttpClient.newCall(request).enqueue(new Callback()
        {
            @Override
            public void onFailure(Call call, IOException e)
            {
                log.debug("Clan Hub HTTP request failed: {}", e.getMessage());
                onError.accept("Connection failed: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response)
            {
                try (Response res = response)
                {
                    ResponseBody body = res.body();
                    String bodyStr = body != null ? body.string() : "";
                    if (!res.isSuccessful())
                    {
                        String msg = "HTTP " + res.code();
                        if (!bodyStr.isBlank())
                        {
                            msg += ": " + bodyStr;
                        }
                        onError.accept(msg);
                        return;
                    }
                    onSuccess.accept(gson.fromJson(bodyStr, responseType));
                }
                catch (Exception ex)
                {
                    log.warn("Failed parsing Clan Hub server response", ex);
                    onError.accept("Invalid server response: " + ex.getMessage());
                }
            }
        });
    }
}
