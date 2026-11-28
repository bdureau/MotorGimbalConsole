//package com.altimeter.bdureau.bearconsole;
package com.motorgimbalconsole.help;

//import android.support.v7.app.AppCompatActivity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;

import com.motorgimbalconsole.ConsoleApplication;
import com.motorgimbalconsole.R;

import java.io.IOException;
import java.io.InputStream;

/**
 * @description: This read and display the html help file
 * @author: boris.dureau@neuf.fr
 **/

public class HelpActivity extends AppCompatActivity {
    private static final String HELP_ASSET_DIR = "help/";
    private static final String HELP_ASSET_URL = "file:///android_asset/" + HELP_ASSET_DIR;
    Button btnDismiss;
    WebView webView;
    ConsoleApplication myBT;

    @Override
    protected void attachBaseContext(Context base) {
        // Display this screen in the language selected in the application settings
        super.attachBaseContext(ConsoleApplication.localizedContext(base));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //get the bluetooth Application pointer
        myBT = (ConsoleApplication) getApplication();

        setContentView(R.layout.activity_help);
        webView = (WebView) findViewById(R.id.webView);

        WebSettings webSetting = webView.getSettings();
        webSetting.setBuiltInZoomControls(true);
        webSetting.setJavaScriptEnabled(true);

        webView.setWebViewClient(new WebViewClient());
        Intent newint = getIntent();
        String FileName = newint.getStringExtra("help_file");

        // Help page in the language selected in the application settings (or the phone
        // language), falling back to the English page if it has not been translated
        String language = ConsoleApplication.resolveContentLanguage(
                ConsoleApplication.readLanguageSetting(this));
        webView.loadUrl(HELP_ASSET_URL + helpFileFor(FileName, language));
        btnDismiss = (Button) findViewById(R.id.butClose);
        btnDismiss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();      //exit the help activity
            }
        });
    }

    /**
     * Returns the name of the help file to display: FileName_xx.html for a translated
     * language, FileName.html for English or when the translated page is missing.
     *
     * @param fileName help page name without language suffix nor extension
     * @param language ISO 639 language code
     * @return the file name inside assets/help
     */
    private String helpFileFor(String fileName, String language) {
        if (fileName == null || fileName.isEmpty()) {
            fileName = "help";
        }
        if (!"en".equals(language)) {
            String translated = fileName + "_" + language + ".html";
            if (helpAssetExists(translated)) {
                return translated;
            }
        }
        return fileName + ".html";
    }

    /**
     * Tells whether a file exists in assets/help.
     *
     * @param name file name
     * @return true if the file can be opened
     */
    private boolean helpAssetExists(String name) {
        try (InputStream ignored = getAssets().open(HELP_ASSET_DIR + name)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private class WebViewClient extends android.webkit.WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return super.shouldOverrideUrlLoading(view, url);
        }
    }
}
