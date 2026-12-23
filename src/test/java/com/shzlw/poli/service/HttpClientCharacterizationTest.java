package com.shzlw.poli.service;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.atomic.AtomicReference;

public class HttpClientCharacterizationTest {

    private HttpClient build(AtomicReference<Request> seen, String body) {
        OkHttpClient ok = new OkHttpClient.Builder().addInterceptor(chain -> {
            seen.set(chain.request());
            return new Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(ResponseBody.create(body, MediaType.parse("text/plain")))
                    .build();
        }).build();
        HttpClient client = new HttpClient();
        ReflectionTestUtils.setField(client, "okHttpClient", ok);
        return client;
    }

    @Test
    public void testGet() throws Exception {
        AtomicReference<Request> seen = new AtomicReference<>();
        byte[] out = build(seen, "hello").get("http://example.invalid/a");
        Assert.assertArrayEquals("hello".getBytes("UTF-8"), out);
        Assert.assertEquals("GET", seen.get().method());
        Assert.assertEquals("http://example.invalid/a", seen.get().url().toString());
    }

    @Test
    public void testPostJson() throws Exception {
        AtomicReference<Request> seen = new AtomicReference<>();
        byte[] out = build(seen, "ok").postJson("http://example.invalid/b", "{\"a\":1}");
        Assert.assertArrayEquals("ok".getBytes("UTF-8"), out);
        Assert.assertEquals("POST", seen.get().method());
        Assert.assertEquals("application/json; charset=utf-8", seen.get().body().contentType().toString());
        Assert.assertEquals(7L, seen.get().body().contentLength());
    }
}
