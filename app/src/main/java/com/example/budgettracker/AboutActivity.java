/*
 * AboutActivity.java
 * ------------------------------------------------------------
 * WHAT:  The "About" screen (opened from the ⋮ menu in MainActivity).
 *        Shows a short how-to, the credits, and a WebView with our own
 *        "Student money tips" page.
 *        - The tips page is HTML written here in Java and coloured with
 *          the app's colours, so it also works in dark mode.
 *        - At the bottom, one link opens the Wikipedia article
 *          "Personal budget" inside the same WebView.
 * LAYOUT: activity_about.xml (ScrollView > LinearLayout > TextViews + WebView)
 * CHECKLIST: Web View with Scroll View
 * NOTE:  the tips show without internet; only the Wikipedia link needs
 *        the INTERNET permission in AndroidManifest.xml.
 * ROTATE: turning the phone rebuilds the screen, so onSaveInstanceState keeps
 *         the WebView's page (e.g. Wikipedia) and onCreate puts it back.
 */
package com.example.budgettracker;

import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class AboutActivity extends AppCompatActivity {

    WebView webAbout;   // a field, so onSaveInstanceState can reach it too

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);   // draw the XML screen

        webAbout = findViewById(R.id.webAbout);

        // open links inside OUR WebView, not by jumping out to Chrome
        webAbout.setWebViewClient(new WebViewClient());

        // the phone was turned: put back the page that was open (tips or Wikipedia)
        if (savedInstanceState != null) {
            webAbout.restoreState(savedInstanceState);
            return;
        }

        // the app's colours as hex codes for the HTML (light or dark mode values)
        String text = hex(R.color.ink);
        String back = hex(R.color.paper);
        String grey = hex(R.color.grey_text);
        String amber = hex(R.color.amber);

        // our own small web page: a title, 6 tips, and a link
        String html = "<html><head>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
                + "<style>"
                + "body{font-family:sans-serif;margin:0;padding:4px 2px;"
                + "background:" + back + ";color:" + text + ";font-size:15px;line-height:1.45}"
                + "h2{font-size:18px;margin:0 0 8px}"
                + "li{margin-bottom:8px}"
                + "b{color:" + amber + "}"
                + "p{color:" + grey + ";font-size:14px}"
                + "a{color:" + amber + ";font-weight:bold}"
                + "</style></head><body>"
                + "<h2>Student money tips</h2>"
                + "<ol>"
                + "<li><b>50 / 30 / 20</b>: about 50% for needs, 30% for wants, 20% for savings.</li>"
                + "<li><b>Set a budget</b> at the start of each month with <i>Add budget</i>.</li>"
                + "<li><b>Be honest</b> with the Essential switch. Rent is essential, cinema is not.</li>"
                + "<li><b>Bills that repeat</b> (phone, gym): tick <i>Repeats every month</i>.</li>"
                + "<li><b>Small things add up</b>: a €3.50 coffee every weekday is about €70 a month.</li>"
                + "<li><b>Check the Summary tab</b> once a week and compare with last month.</li>"
                + "</ol>"
                + "<p>Want to read more? <a href='https://en.wikipedia.org/wiki/Personal_budget'>"
                + "Personal budget on Wikipedia</a></p>"
                + "</body></html>";

        // show the HTML text (no internet needed for this part)
        webAbout.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }

    // called just before the screen is rebuilt (e.g. the phone is turned):
    // the WebView writes its open page + history into the Bundle
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webAbout.saveState(outState);
    }

    // turns a colour resource into a hex code style text for CSS
    String hex(int colorRes) {
        int color = ContextCompat.getColor(this, colorRes);
        return String.format("#%06X", 0xFFFFFF & color);   // drop the alpha part
    }
}
