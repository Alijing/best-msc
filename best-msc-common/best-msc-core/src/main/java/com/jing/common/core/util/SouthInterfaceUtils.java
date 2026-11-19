package com.jing.common.core.util;

import com.jing.common.core.base.R;
import com.jing.common.core.enums.ResultEnum;
import com.jing.common.core.vo.ResponseData;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.cookie.BasicCookieStore;
import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.cookie.CookieStore;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.entity.mime.StringBody;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.ConnectException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用于远程调用http接口的工具类（HttpClient 5）
 *
 * @author : jing
 * @since : 2025/3/6 17:37
 */
public class SouthInterfaceUtils {

    private static final Logger southIfLogger = LoggerFactory.getLogger(SouthInterfaceUtils.class);

    public static final ThreadLocal<List<Cookie>> cookies = new ThreadLocal<>();
    public static final ThreadLocal<Boolean> needCookie = new ThreadLocal<>();
    public static final ThreadLocal<List<Cookie>> returnCookies = new ThreadLocal<>();
    private static final ThreadLocal<CookieStore> COOKIE_STORE = new ThreadLocal<>();

    private static RequestConfig requestConfig;

    /**
     * 共享连接池：使用系统默认 SSL 信任库（不再 TrustAll）
     */
    private static final PoolingHttpClientConnectionManager CONNECTION_MANAGER =
            PoolingHttpClientConnectionManagerBuilder.create()
                    .setMaxConnTotal(200)
                    .setMaxConnPerRoute(50)
                    .build();

    /** 无 Cookie 场景复用的客户端（勿在请求后 close） */
    private static volatile CloseableHttpClient sharedClient;

    public static void init(Integer socketTimeout, Integer connectTimeout, Integer connectionRequestTimeout) {
        int so = (Integer) ObjectUtils.defaultIfNull(socketTimeout, 15000);
        int ct = (Integer) ObjectUtils.defaultIfNull(connectTimeout, 15000);
        int crt = (Integer) ObjectUtils.defaultIfNull(connectionRequestTimeout, 15000);
        requestConfig = RequestConfig.custom()
                .setResponseTimeout(Timeout.ofMilliseconds(so))
                .setConnectTimeout(Timeout.ofMilliseconds(ct))
                .setConnectionRequestTimeout(Timeout.ofMilliseconds(crt))
                .build();
    }

    public static <T> ResponseData<T> sendHttpRequest(String httpUrl, HttpMethod method, Map<String, String> headers,
                                                      Object params, Class<T> resultClass) throws RuntimeException {
        return sendHttpRequest(httpUrl, method, headers, params, (Type) resultClass);
    }

    public static <T> ResponseData<T> sendHttpRequest(String httpUrl, HttpMethod method, Map<String, String> headers,
                                                      Object params, Type resultClass) throws RuntimeException {
        String contentType = getContentType(headers);
        if (!HttpMethod.GET.equals(method) && (headers == null || contentType == null)) {
            throw new RuntimeException("headers信息content-type为空！");
        }
        Object _params = "";
        if (params != null) {
            contentType = contentType.toLowerCase();
            if ("".equals(contentType) || contentType.contains("application/x-www-form-urlencoded")
                    || contentType.contains("multipart/form-data")) {
                _params = params instanceof String ? JsonUtils.toBean((String) params, Map.class) : params;
            } else if (contentType.contains("application/json") || StringUtils.contains(contentType, "application/[\\S]+\\+json")) {
                _params = params instanceof String ? params : JsonUtils.toJson(params);
            } else {
                _params = params.toString();
            }
        }
        return doSendHttpRequest(httpUrl, method, headers, _params, resultClass);
    }

    public static <T> T sendHttpPost(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpPost(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpPost(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
        }
        return (T) doSendHttpRequest(httpUrl, HttpMethod.POST, headers, params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpPostWithJson(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpPostWithJson(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpPostWithJson(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/json;charset=UTF-8");
        }
        String _params = params instanceof String ? (String) params : JsonUtils.toJson(params);
        return (T) doSendHttpRequest(httpUrl, HttpMethod.POST, headers, _params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpPut(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpPut(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpPut(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
        }
        return (T) doSendHttpRequest(httpUrl, HttpMethod.PUT, headers, params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpPutWithJson(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpPutWithJson(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpPutWithJson(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/json;charset=UTF-8");
        }
        String _params = params instanceof String ? (String) params : JsonUtils.toJson(params);
        return (T) doSendHttpRequest(httpUrl, HttpMethod.PUT, headers, _params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpPatch(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpPatch(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpPatch(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
        }
        return (T) doSendHttpRequest(httpUrl, HttpMethod.PATCH, headers, params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpPatchWithJson(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpPatchWithJson(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpPatchWithJson(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/json;charset=UTF-8");
        }
        String _params = params instanceof String ? (String) params : JsonUtils.toJson(params);
        return (T) doSendHttpRequest(httpUrl, HttpMethod.PATCH, headers, _params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpDelete(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpDelete(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpDelete(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
        }
        return (T) doSendHttpRequest(httpUrl, HttpMethod.DELETE, headers, params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpDeleteWithJson(String httpUrl, Map<String, String> headers, Object params, Class<T> resultClass) {
        return sendHttpDeleteWithJson(httpUrl, headers, params, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpDeleteWithJson(String httpUrl, Map<String, String> headers, Object params, Type resultClass) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        if (getContentType(headers) == null) {
            headers.put("Content-Type", "application/json;charset=UTF-8");
        }
        String _params = params instanceof String ? (String) params : JsonUtils.toJson(params);
        return (T) doSendHttpRequest(httpUrl, HttpMethod.DELETE, headers, _params, resultClass).getResponseBody();
    }

    public static <T> T sendHttpGet(String httpUrl, Map<String, String> headers, Class<T> resultClass) {
        return sendHttpGet(httpUrl, headers, (Type) resultClass);
    }

    @SuppressWarnings("unchecked")
    public static <T> T sendHttpGet(String httpUrl, Map<String, String> headers, Type resultClass) {
        return (T) doSendHttpRequest(httpUrl, HttpMethod.GET, headers, null, resultClass).getResponseBody();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> ResponseData<T> doSendHttpRequest(String httpUrl, HttpMethod method, Map<String, String> headers,
                                                         Object params, Type resultClass) throws RuntimeException {
        if (southIfLogger.isDebugEnabled()) {
            String s = "【南向接口调用】 路径：<" + httpUrl + ">，头信息：<" + JsonUtils.toJson(headers) + ">";
            if (params != null) {
                s += "，参数：<" + (params instanceof String ? params : JsonUtils.toJson(params)) + ">";
            }
            if (cookies.get() != null) {
                s += "，cookie：<" + JsonUtils.toJson(cookies.get()) + ">";
            }
            southIfLogger.debug(s);
        }
        String contentType = getContentType(headers);
        if (!HttpMethod.GET.equals(method) && (headers == null || contentType == null)) {
            throw new RuntimeException("headers信息content-type为空！");
        }

        CloseableHttpClient httpClient = null;
        boolean closeClient = false;
        CloseableHttpResponse response = null;
        ResponseData responseData = null;
        try {
            ClassicRequestBuilder builder = ClassicRequestBuilder.create(method.name())
                    .setUri(httpUrl);

            if (headers != null && !headers.isEmpty()) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    builder.setHeader(entry.getKey(), entry.getValue());
                }
            }

            if (params != null && (HttpMethod.POST.equals(method) || HttpMethod.PUT.equals(method)
                    || HttpMethod.PATCH.equals(method) || HttpMethod.DELETE.equals(method))) {
                String charsetName = "UTF-8";
                String[] types = contentType.split(";");
                for (String type : types) {
                    String[] typeParam = type.split("=");
                    if (typeParam.length == 2 && "charset".equalsIgnoreCase(typeParam[0].trim())) {
                        charsetName = typeParam[1].trim();
                        break;
                    }
                }
                Charset charset = Charset.forName(charsetName);
                if (params instanceof String) {
                    StringEntity stringEntity = new StringEntity((String) params, ContentType.parse(contentType));
                    builder.setEntity(stringEntity);
                } else if (params instanceof Map && contentType.contains("multipart/form-data")) {
                    builder.removeHeaders("content-type");
                    Map<String, Object> _params = (Map<String, Object>) params;
                    MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
                    for (Map.Entry<String, Object> entry : _params.entrySet()) {
                        Object value = entry.getValue();
                        String key = entry.getKey();
                        if (value instanceof InputStream) {
                            Object fileName = _params.get(key + ".name");
                            multipartEntityBuilder.addBinaryBody(key, (InputStream) value, ContentType.MULTIPART_FORM_DATA,
                                    fileName != null ? fileName.toString() : key);
                        } else if (value instanceof byte[]) {
                            Object fileName = _params.get(key + ".name");
                            multipartEntityBuilder.addBinaryBody(key, (byte[]) value, ContentType.MULTIPART_FORM_DATA,
                                    fileName != null ? fileName.toString() : key);
                        } else if (value instanceof File) {
                            File file = (File) value;
                            multipartEntityBuilder.addBinaryBody(key, file, ContentType.MULTIPART_FORM_DATA, file.getName());
                        } else {
                            multipartEntityBuilder.addPart(key,
                                    new StringBody(value != null ? value.toString() : "",
                                            ContentType.create("text/plain", StandardCharsets.UTF_8)));
                        }
                    }
                    builder.setEntity(multipartEntityBuilder.build());
                } else {
                    Collection<String> fieldNames = ReflectUtils.getAllFieldName(params);
                    List<NameValuePair> formParams = new ArrayList<>();
                    for (String field : fieldNames) {
                        Object value = PropertyUtils.getProperty(params, field);
                        formParams.add(new BasicNameValuePair(field, value != null ? value.toString() : ""));
                    }
                    builder.setEntity(new UrlEncodedFormEntity(formParams, charset));
                }
            }

            ClassicHttpRequest httpRequest = builder.build();
            ClientHolder holder = getHttpClient();
            httpClient = holder.client;
            closeClient = holder.closeAfterUse;
            response = httpClient.execute(httpRequest);
            Boolean need = SouthInterfaceUtils.needCookie.get();
            if (need != null && need && COOKIE_STORE.get() != null) {
                SouthInterfaceUtils.returnCookies.set(COOKIE_STORE.get().getCookies());
            }
            responseData = getResponseData(response, resultClass);
        } catch (Exception e) {
            if (southIfLogger.isErrorEnabled()) {
                southIfLogger.error(e.getMessage(), e);
            }
            responseData = new ResponseData();
            if (e instanceof ConnectException || (e.getCause() instanceof ConnectException)) {
                responseData.setStatus(HttpStatus.SC_BAD_GATEWAY);
                responseData.setResponseBody(R.fail(ResultEnum.SERVICE_UNAVAILABLE.getCode(), ResultEnum.SERVICE_UNAVAILABLE.getMessage()));
            }
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                if (closeClient && httpClient != null) {
                    httpClient.close();
                }
            } catch (IOException e) {
                if (southIfLogger.isErrorEnabled()) {
                    southIfLogger.error(e.getMessage(), e);
                }
            }
            clearRequestThreadLocals();
        }
        if (southIfLogger.isDebugEnabled()) {
            southIfLogger.debug("【南向接口返回JSON格式化】" + JsonUtils.toJson(responseData));
        }
        return responseData;
    }

    /**
     * 获取客户端：无 Cookie 时复用共享实例；有 Cookie 时基于共享连接池临时构建（关闭客户端不影响池）。
     */
    private static ClientHolder getHttpClient() {
        List<Cookie> cookieList = SouthInterfaceUtils.cookies.get();
        Boolean need = SouthInterfaceUtils.needCookie.get();
        if (cookieList == null && (need == null || !need)) {
            return new ClientHolder(sharedClient(), false);
        }
        CookieStore cookieStore = new BasicCookieStore();
        COOKIE_STORE.set(cookieStore);
        addCookies(cookieStore);
        CloseableHttpClient client = HttpClients.custom()
                .setConnectionManager(CONNECTION_MANAGER)
                .setConnectionManagerShared(true)
                .setDefaultRequestConfig(getRequestConfig())
                .setDefaultCookieStore(cookieStore)
                .build();
        return new ClientHolder(client, true);
    }

    private static void addCookies(CookieStore cookieStore) {
        List<Cookie> cookieList = SouthInterfaceUtils.cookies.get();
        if (cookieStore != null && cookieList != null && !cookieList.isEmpty()) {
            for (Cookie cookie : cookieList) {
                cookieStore.addCookie(cookie);
            }
        }
    }

    /**
     * 清理本次请求相关的 ThreadLocal，避免线程池场景泄漏。
     * {@link #returnCookies} 留给调用方读取后自行 {@code returnCookies.remove()}。
     */
    public static void clearRequestThreadLocals() {
        cookies.remove();
        needCookie.remove();
        COOKIE_STORE.remove();
    }

    private static final class ClientHolder {
        private final CloseableHttpClient client;
        private final boolean closeAfterUse;

        private ClientHolder(CloseableHttpClient client, boolean closeAfterUse) {
            this.client = client;
            this.closeAfterUse = closeAfterUse;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> ResponseData<T> getResponseData(CloseableHttpResponse response, Type resultClass) {
        ResponseData data = new ResponseData();
        try {
            String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            data.setResponseBody(JsonUtils.toBean(responseBody, resultClass));
            Header[] headers = response.getHeaders();
            Map<String, String> headerMap = new HashMap<>();
            for (Header header : headers) {
                headerMap.put(header.getName(), header.getValue());
            }
            data.setResponseHeaders(headerMap);
            data.setStatus(response.getCode());
        } catch (Exception e) {
            if (southIfLogger.isErrorEnabled()) {
                southIfLogger.error(e.getMessage(), e);
            }
        }
        return data;
    }

    private static String getContentType(Map<String, String> headers) {
        if (headers == null) {
            return null;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if ("content-type".equalsIgnoreCase(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    public static RequestConfig getRequestConfig() {
        if (requestConfig == null) {
            init(null, null, null);
        }
        return requestConfig;
    }

    private static CloseableHttpClient sharedClient() {
        CloseableHttpClient local = sharedClient;
        if (local == null) {
            synchronized (SouthInterfaceUtils.class) {
                local = sharedClient;
                if (local == null) {
                    local = HttpClients.custom()
                            .setConnectionManager(CONNECTION_MANAGER)
                            .setConnectionManagerShared(true)
                            .setDefaultRequestConfig(getRequestConfig())
                            .build();
                    sharedClient = local;
                }
            }
        }
        return local;
    }

    public enum HttpMethod {
        GET, HEAD, POST, PUT, DELETE, CONNECT, OPTIONS, TRACE, PATCH
    }
}
