package app.phydemo.rayopticsgallery;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.MimeTypeMap;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Main Activity for Ray Optics Gallery App
 * Designed for smart monitors/whiteboards in schools and institutes
 * Opens directly to the gallery page in fullscreen mode
 */
public class MainActivity extends AppCompatActivity {

  private static final String TAG = "RayOpticsGallery";
  private WebView webView;

  // Base URL for serving assets - using a custom domain to handle paths properly
  private static final String BASE_URL = "https://app.local/";
  private static final String ASSET_PATH = "www/";
  private static final String START_PATH = "gallery/index.html";

  @SuppressLint("SetJavaScriptEnabled")
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    // Set fullscreen mode before setting content view
    setupFullscreen();

    setContentView(R.layout.activity_main);

    webView = findViewById(R.id.webview);
    setupWebView();

    // Load gallery directly using our custom base URL
    webView.loadUrl(BASE_URL + START_PATH);
  }

  private void setupFullscreen() {
    // Keep screen on for smart monitors/whiteboards
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

    // Fullscreen mode
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
      WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(),
          getWindow().getDecorView());
      controller.hide(WindowInsetsCompat.Type.systemBars());
      controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    } else {
      // For older Android versions (API 21+)
      getWindow().getDecorView().setSystemUiVisibility(
          View.SYSTEM_UI_FLAG_LAYOUT_STABLE
              | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
              | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
              | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
              | View.SYSTEM_UI_FLAG_FULLSCREEN
              | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
  }

  @SuppressLint("SetJavaScriptEnabled")
  private void setupWebView() {
    WebSettings webSettings = webView.getSettings();

    // Enable JavaScript (required for the simulation)
    webSettings.setJavaScriptEnabled(true);

    // Enable DOM storage
    webSettings.setDomStorageEnabled(true);

    // Enable zoom controls for whiteboard interaction
    webSettings.setBuiltInZoomControls(true);
    webSettings.setDisplayZoomControls(false);

    // Support for older Android versions
    webSettings.setAllowFileAccess(true);
    webSettings.setAllowContentAccess(true);

    // Cache settings - use cache when available
    webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
    webSettings.setDatabaseEnabled(true);

    // Enable hardware acceleration for better performance
    webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

    // Allow file access from file URLs (for local assets)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
      webSettings.setAllowFileAccessFromFileURLs(true);
      webSettings.setAllowUniversalAccessFromFileURLs(true);
    }

    // Support for mixed content (for older WebViews)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
      webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
    }

    // Use wide viewport for better rendering
    webSettings.setUseWideViewPort(true);
    webSettings.setLoadWithOverviewMode(true);

    // Set WebView client to handle navigation and intercept requests
    webView.setWebViewClient(new LocalAssetWebViewClient());

    // Enable WebChromeClient for JavaScript alerts and progress
    webView.setWebChromeClient(new WebChromeClient());
  }

  /**
   * Custom WebViewClient that intercepts all requests and serves local assets
   * This solves path resolution, navigation, and redirect issues
   */
  private class LocalAssetWebViewClient extends WebViewClient {

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
      String url = request.getUrl().toString();
      Log.d(TAG, "shouldOverrideUrlLoading: " + url);

      // Handle our custom base URL - let WebView handle it
      if (url.startsWith(BASE_URL)) {
        return false;
      }

      // Handle absolute paths (e.g., /gallery, /simulator)
      if (url.startsWith("/")) {
        String newUrl = BASE_URL + url.substring(1);
        view.loadUrl(newUrl);
        return true;
      }

      // Handle file:// URLs - convert to our base URL
      if (url.startsWith("file:///android_asset/www/")) {
        String path = url.replace("file:///android_asset/www/", "");
        view.loadUrl(BASE_URL + path);
        return true;
      }

      // Allow external URLs to be handled by the browser (if needed)
      // For now, keep everything in the app
      return false;
    }

    @Override
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
      String url = request.getUrl().toString();

      // Only intercept our custom base URL requests
      if (url.startsWith(BASE_URL)) {
        String assetPath = url.replace(BASE_URL, "");
        return loadAsset(assetPath);
      }

      return super.shouldInterceptRequest(view, request);
    }

    /**
     * Load an asset file and return as WebResourceResponse
     */
    private WebResourceResponse loadAsset(String path) {
      try {
        // Normalize the path
        path = normalizePath(path);

        // Handle directory requests (add index.html)
        if (path.isEmpty() || path.endsWith("/")) {
          path = path + "index.html";
        }

        // Check if path exists, if not try adding index.html
        String fullPath = ASSET_PATH + path;
        InputStream inputStream = null;

        try {
          inputStream = getAssets().open(fullPath);
        } catch (IOException e) {
          // Try with index.html appended
          if (!path.contains(".")) {
            try {
              String pathWithIndex = path + "/index.html";
              fullPath = ASSET_PATH + pathWithIndex;
              inputStream = getAssets().open(fullPath);
              path = pathWithIndex;
            } catch (IOException e2) {
              // Try .html extension
              try {
                String pathWithHtml = path + ".html";
                fullPath = ASSET_PATH + pathWithHtml;
                inputStream = getAssets().open(fullPath);
                path = pathWithHtml;
              } catch (IOException e3) {
                Log.e(TAG, "Asset not found: " + path);
                return null;
              }
            }
          } else {
            Log.e(TAG, "Asset not found: " + fullPath);
            return null;
          }
        }

        String mimeType = getMimeType(path);
        String encoding = mimeType.startsWith("text/") ||
            mimeType.equals("application/javascript") ||
            mimeType.equals("application/json") ? "UTF-8" : null;

        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Cache-Control", "max-age=31536000");

        Log.d(TAG, "Serving asset: " + fullPath + " as " + mimeType);

        return new WebResourceResponse(mimeType, encoding, 200, "OK", headers, inputStream);

      } catch (Exception e) {
        Log.e(TAG, "Error loading asset: " + path, e);
        return null;
      }
    }

    /**
     * Normalize path by resolving . and .. segments
     */
    private String normalizePath(String path) {
      // Remove query string and fragment
      int queryIndex = path.indexOf('?');
      if (queryIndex > 0) {
        path = path.substring(0, queryIndex);
      }
      int fragmentIndex = path.indexOf('#');
      if (fragmentIndex > 0) {
        path = path.substring(0, fragmentIndex);
      }

      // Remove leading slash
      if (path.startsWith("/")) {
        path = path.substring(1);
      }

      // Decode URL encoding
      try {
        path = Uri.decode(path);
      } catch (Exception e) {
        // Ignore decoding errors
      }

      // Resolve . and .. segments
      String[] segments = path.split("/");
      ArrayList<String> normalizedSegments = new ArrayList<>();

      for (String segment : segments) {
        if (segment.equals("..")) {
          if (!normalizedSegments.isEmpty()) {
            normalizedSegments.remove(normalizedSegments.size() - 1);
          }
        } else if (!segment.equals(".") && !segment.isEmpty()) {
          normalizedSegments.add(segment);
        }
      }

      StringBuilder result = new StringBuilder();
      for (int i = 0; i < normalizedSegments.size(); i++) {
        if (i > 0)
          result.append("/");
        result.append(normalizedSegments.get(i));
      }

      return result.toString();
    }

    /**
     * Get MIME type from file extension
     */
    private String getMimeType(String path) {
      String extension = "";
      int lastDot = path.lastIndexOf('.');
      if (lastDot > 0) {
        extension = path.substring(lastDot + 1).toLowerCase();
      }

      // Common MIME types
      switch (extension) {
        case "html":
        case "htm":
          return "text/html";
        case "js":
          return "application/javascript";
        case "mjs":
          return "application/javascript";
        case "css":
          return "text/css";
        case "json":
          return "application/json";
        case "png":
          return "image/png";
        case "jpg":
        case "jpeg":
          return "image/jpeg";
        case "gif":
          return "image/gif";
        case "svg":
          return "image/svg+xml";
        case "ico":
          return "image/x-icon";
        case "webp":
          return "image/webp";
        case "avif":
          return "image/avif";
        case "woff":
          return "font/woff";
        case "woff2":
          return "font/woff2";
        case "ttf":
          return "font/ttf";
        case "eot":
          return "application/vnd.ms-fontobject";
        case "otf":
          return "font/otf";
        case "xml":
          return "application/xml";
        case "txt":
          return "text/plain";
        case "md":
          return "text/markdown";
        case "pdf":
          return "application/pdf";
        case "mp3":
          return "audio/mpeg";
        case "mp4":
          return "video/mp4";
        case "webm":
          return "video/webm";
        case "ogg":
          return "audio/ogg";
        case "wav":
          return "audio/wav";
        case "wasm":
          return "application/wasm";
        default:
          String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
          return mimeType != null ? mimeType : "application/octet-stream";
      }
    }

    @Override
    public void onPageFinished(WebView view, String url) {
      super.onPageFinished(view, url);
      Log.d(TAG, "Page finished: " + url);
      // Ensure fullscreen is maintained after page load
      setupFullscreen();
    }

    @Override
    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
      Log.e(TAG, "WebView error: " + errorCode + " - " + description + " for " + failingUrl);
      super.onReceivedError(view, errorCode, description, failingUrl);
    }
  }

  @Override
  public void onBackPressed() {
    // Handle back button to navigate within WebView
    if (webView.canGoBack()) {
      webView.goBack();
    } else {
      super.onBackPressed();
    }
  }

  @Override
  protected void onResume() {
    super.onResume();
    setupFullscreen();
    webView.onResume();
  }

  @Override
  protected void onPause() {
    super.onPause();
    webView.onPause();
  }

  @Override
  protected void onDestroy() {
    if (webView != null) {
      webView.destroy();
    }
    super.onDestroy();
  }

  @Override
  public void onWindowFocusChanged(boolean hasFocus) {
    super.onWindowFocusChanged(hasFocus);
    if (hasFocus) {
      setupFullscreen();
    }
  }
}
