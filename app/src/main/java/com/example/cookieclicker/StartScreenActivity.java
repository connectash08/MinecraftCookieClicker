package com.example.cookieclicker;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class StartScreenActivity extends AppCompatActivity {

    //private MediaPlayer bgMusicClassic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.startscreenactivity);
        //The start button to swiitch to the game activity
        Button startButton = findViewById(R.id.startButton);
        //bgMusicClassic = MediaPlayer.create(this, R.raw.minecraft_music);
        //bgMusicClassic.setLooping(true);
        //bgMusicClassic.start();
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* A new intent is created between StartScreenActivity and MainActivity to switch
                activities once the start button is clicked by the user anf finishes after the
                activity switch is complete.
                */
                Intent intent = new Intent(StartScreenActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

}
