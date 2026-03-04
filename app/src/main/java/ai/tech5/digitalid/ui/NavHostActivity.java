package ai.tech5.digitalid.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.NavHostActivityBinding;


public class NavHostActivity extends AppCompatActivity {

    NavHostActivityBinding binding;

    NavController navController;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        binding = NavHostActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.getRoot().findViewById(R.id.toolbar));


        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(navController.getGraph()).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);


    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main_menu, menu);


        handleNavDestinationChange(menu);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            navController
                    .navigate(R.id.action_home_fragment_to_new_settings_fragment);
        }

        return super.onOptionsItemSelected(item);
    }


    private void handleNavDestinationChange(Menu menu) {


        MenuItem settingsMenu = menu.findItem(R.id.action_settings);


        settingsMenu.setVisible(false);


        navController.addOnDestinationChangedListener((navController2, navDestination, bundle) -> {

            boolean showSettingsMenu = navDestination.getId() == R.id.home_fragment;

            settingsMenu.setVisible(showSettingsMenu);


            ActionBar actionBar = getSupportActionBar();
            if (actionBar == null) {
                return;
            }


            if (navDestination.getId() == R.id.scan_fragment || navDestination.getId() == R.id.facelink_fragment) {


                actionBar.hide();


            } else {

                actionBar.show();

            }

            actionBar.setHomeButtonEnabled(false); // disable the button
            actionBar.setDisplayHomeAsUpEnabled(false); // remove the left caret
            actionBar.setDisplayShowHomeEnabled(false); // remove the icon
            actionBar.setTitle(null);


        });

    }


}
