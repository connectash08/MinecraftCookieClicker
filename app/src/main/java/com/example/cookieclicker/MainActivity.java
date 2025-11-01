package com.example.cookieclicker;

import android.animation.ObjectAnimator;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    //Create variables & UI Components
    TextView scoreText, miningCount, blocksPerSecond;
    ImageView mineBlock;
    Button buyPickaxeButton, buyCobblestoneGenerator;
    private int blocksMined = 0;
    private int miningPower = 1;
    private SoundPool soundPool; //This and the 2 lines below it are used for music & sound effects
    private int upgradeSound;
    private MediaPlayer bgMusic, bgMusic2;
    int pickaxeUpgradeCost = 10;
    int cobblestoneGeneratorCost = 100;
    int blocksPerSecondValue = 0;

    /* Handler is an android class that allows you to schedule when code an be executed, usually
    at some point in the future or repeatedly. Handler and Runnable are used in combination to
    update the block count every second.
    Handler and Runnable instances are created outside of OnCreate() in the 2 lines below */
    private Handler handler = new Handler();

    /*Runnable is used to execute code at some later point in time & is often used in combination
    //with Handler to run tasks periodically.*/
    private Runnable runnable;
    private LinearLayout generatorContainer;
    private int generatorCount = 0;
    ImageView cobblestoneGeneratorIcon, pickaxeImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //All views are assigned IDs to be later used and modified
        scoreText = findViewById(R.id.scoreText);
        mineBlock = findViewById(R.id.mineBlock);
        buyPickaxeButton = findViewById(R.id.buyPickaxe);
        miningCount = findViewById(R.id.pickaxeCount);
        blocksPerSecond = findViewById(R.id.blocksPerSecond);
        buyCobblestoneGenerator = findViewById(R.id.buyCobblestoneGenerator);
        generatorContainer = findViewById(R.id.generatorContainer);
        cobblestoneGeneratorIcon = findViewById(R.id.cobblestoneGeneratorIcon);
        pickaxeImage = findViewById(R.id.pickaxeImage);
        /* Creates soundpool object using builder pattern provided by Android Studio
         to play sound effects, with a maximum of 5 sounds being allowed. It manages
         all the sound effects & allows for customization as well.
         */
        soundPool = new SoundPool.Builder().setMaxStreams(5).build();
        //Loads the upgrade sound effect I had using soundPool
        upgradeSound = soundPool.load(this, R.raw.upgrade_sound, 1);
        /*Background music is played using MediaPlayer, which manages all media like audios and videos
        and it will keep looping as the game is played.
         */
        bgMusic = MediaPlayer.create(this, R.raw.moog_city);
        bgMusic.setLooping(true);
        bgMusic.start();

        /*Runnable is created inside of OnCreate() to constantly keep updating the total block count
        by adding the block multiplier value (# of blocks created per second) to the total count and
        the scoreText that displays the total block count is also updated to reflect this change.
         */
        runnable = new Runnable(){
            @Override
            public void run() {
                blocksMined += blocksPerSecondValue;
                scoreText.setText("Blocks mined: " + blocksMined);
                blocksPerSecond.setText("Blocks per second: " + blocksPerSecondValue);
                Log.d("ValueUpdate", "Blocks Mined: " + blocksMined);
                /* Runnable reschedules itself every second using the line below & loops infinitely until
                it's stopped */
                handler.postDelayed(this, 1000);
            }
        };
        //Starts the execution of the runnable and lets it run immediately
        handler.post(runnable);
    }

    /* The method essentially adds blocks to the total block count whenever the block image on the
    game is pressed, and the blocks added is based off the user's "mining power" which is basically
    increased when they buy upgrades like pickaxes or cobblestone generators. The animation for the
    block image is also played here on click and the createFloatingText() method is also called to
    display the floating number values.
     */
    public void mineBlock(View view){
        blocksMined += miningPower;
        scoreText.setText("Blocks mined: "+blocksMined);
        //soundPool.play(miningSound, 1,1,0,0,1);
        view.animate().scaleX(0.85f).scaleY(0.85f).setDuration(100).withEndAction(() -> view.animate()
                        .scaleX(1f).scaleY(1f).setDuration(100).start())
                .start();
        createFloatingText(view);
    }

    /* The buyPickaxe() method allows the user to buy a pickaxe if they have the needed total blocks
    to buy it, and buying one pickaxe increases your total mining power by 1. It also plays the upgrade sound
    effect after you buy the pickaxe and the cost of the pickaxe is also increased by 10 each time you buy
    a pickaxe. The pickaxe Icon is then rotated after you buy the pickaxe as well.
     */
    public void buyPickaxe(View view){
        if(blocksMined >= pickaxeUpgradeCost){
            blocksMined -= pickaxeUpgradeCost;
            miningPower = miningPower + 1;
            soundPool.play(upgradeSound, 1, 1, 0, 0, 1);
            scoreText.setText("Blocks mined: "+blocksMined);
            buyPickaxeButton.setText("Buy Pickaxe (costs "+(pickaxeUpgradeCost+10)+" blocks)");
            miningCount.setText("Pickaxes Owned - "+miningPower);
            pickaxeUpgradeCost += 10;
        }
        rotateImageAnimation(pickaxeImage);
    }

    /* The buyCobblestoneGenerator() method works similar to the buyPickaxe method where you can buy one
    cobblestone generator if you have the correct # of blocks, where the cobblestone generator icon
    rotates once upon purchase and plays the upgrade sound effect. The price of the generator increases by
    100 blocks for every purchase and this is updated and displayed in the textViews. To display the cobblestone
    generator icons at the bottom of the screen, I used a LinearLayout that adds the generator image to the
    layout every time the cobblestone generator is purchased.
     */
    public void buyCobblestoneGenerator(View view){
        if(blocksMined >= cobblestoneGeneratorCost){
            blocksMined -= cobblestoneGeneratorCost;
            blocksPerSecondValue += 3;  // Add 3 blocks per second
            generatorCount++;
            soundPool.play(upgradeSound, 1, 1, 0, 0, 1);
            scoreText.setText("Blocks mined: " + blocksMined);
            blocksPerSecond.setText("Blocks per second: " + blocksPerSecondValue);
            cobblestoneGeneratorCost += 100;
            rotateImageAnimation(cobblestoneGeneratorIcon);
            buyCobblestoneGenerator.setText("Buy Cobblestone Generator (costs " + cobblestoneGeneratorCost + " blocks)");
            ImageView generatorImage = new ImageView(this);
            generatorImage.setLayoutParams(new LinearLayout.LayoutParams(150, 150));
            generatorImage.setImageResource(R.drawable.cobblestonegenerator);
            generatorContainer.addView(generatorImage);
        }
    }

    //Method for the rotation animation
    public void rotateImageAnimation(ImageView image){
        ObjectAnimator rotateImage = ObjectAnimator.ofFloat(image, "rotation", 0f, 360f);
        rotateImage.setDuration(1000);
        rotateImage.start();
    }

    //Creates and displays the floating text
    private void createFloatingText(View view){
        //The bottom 4 lines essentially creates a TextView for the floating views and sets its properties
        final TextView floatingText = new TextView(this);
        floatingText.setText("+"+miningPower);
        floatingText.setTextColor(getResources().getColor(android.R.color.black));
        floatingText.setTextSize(20);
        /* getLocationOnScreen stores the x and y position of the mineBlock image relative to the
        screen and the blockX and blockY variables have the pixel coordinates of the block's top left corner.
         */
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        int blockX = location[0];
        int blocky = location[1];
        /* The width and height of the block image is retrieved and is used to help position the floating
        text correctly. Random offsets are generated to make the floating text appear at different areas
        within the block area and ensures randomness in position.
         */
        int blockWidth = mineBlock.getWidth();
        int blockHeight = mineBlock.getHeight();
        Random random = new Random();
        int offsetX = random.nextInt(blockWidth) - (blockWidth/2);
        int offsetY = random.nextInt(blockHeight) - (blockHeight/2);
        /* Centers the floating text over the block & utilizes the random offsets from above to
        ensure random positions. The floating text is then dynamically added to the RelativeLayout
        and is animated to rise upwards for 100 pixels and gradually disappears in 800ms.
         */
        floatingText.setX(blockX + blockWidth / 2f + offsetX);
        floatingText.setY(blocky + blockHeight/2f + offsetY);
        ((RelativeLayout) findViewById(R.id.main)).addView(floatingText);
        floatingText.animate().translationYBy(-100).alpha(0).setDuration(800).withEndAction(() -> {
            ((RelativeLayout) findViewById(R.id.main)).removeView(floatingText);
        }).start();
    }

    protected void onDestroy(){
        super.onDestroy();
        bgMusic.release();
        soundPool.release();
        /* The runnable is stopped using the line below to prevent any memory leaks from occurring
        and stops the scheduled task.
         */
        handler.removeCallbacks(runnable);
    }
}