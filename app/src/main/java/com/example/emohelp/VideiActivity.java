package com.example.emohelp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class VideiActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_videi);

        Button openVideoButton1 = findViewById(R.id.openVideoButton1);
        Button openVideoButton2 = findViewById(R.id.openVideoButton2);
        Button openVideoButton3 = findViewById(R.id.openVideoButton3);
        Button openVideoButton4 = findViewById(R.id.openVideoButton4);
        Button openVideoButton5 = findViewById(R.id.openVideoButton5);
        Button openVideoButton6 = findViewById(R.id.openVideoButton6);

        openVideoButton1.setOnClickListener(v -> {
            String videoUrl1 = "https://www.youtube.com/watch?v=4Tr0otuiQuU";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl1));
            startActivity(intent);
        });

        openVideoButton2.setOnClickListener(v -> {
            String videoUrl2 = "https://www.youtube.com/watch?v=-ywL_zokELE";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl2));
            startActivity(intent);
        });

        openVideoButton3.setOnClickListener(v -> {
            String videoUrl3 = "https://www.youtube.com/watch?v=ykA6lBQyW-k&t=1s";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl3));
            startActivity(intent);
        });

        openVideoButton4.setOnClickListener(v -> {
            String videoUrl4 = "https://www.youtube.com/watch?v=Bov69XmoPoY";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl4));
            startActivity(intent);
        });

        openVideoButton5.setOnClickListener(v -> {
            String videoUrl5 = "https://www.youtube.com/watch?v=6MYGaUipOR4";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl5));
            startActivity(intent);
        });

        openVideoButton6.setOnClickListener(v -> {
            String videoUrl6 = "https://www.youtube.com/watch?v=WcIcVapfqXw";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl6));
            startActivity(intent);
        });

        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> onBackPressed());
    }
}
