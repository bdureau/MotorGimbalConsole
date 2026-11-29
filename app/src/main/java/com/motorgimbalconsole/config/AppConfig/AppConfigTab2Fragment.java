package com.motorgimbalconsole.config.AppConfig;

import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import com.motorgimbalconsole.config.ConfigTabFragment;

import com.motorgimbalconsole.ConsoleApplication;
import com.motorgimbalconsole.R;

import java.util.Locale;

/*
 * AppConfigTab2Fragment.java
 *
 * @author boris.dureau@neuf.fr
 *
 * Description: Second tab of the application settings: talking telemetry. Selects the flight
 * events that are announced (lift-off, burnout, apogee, drogue, landing, altitude, warnings)
 * and the voice, with a button to test it.
 */
public class AppConfigTab2Fragment extends ConfigTabFragment {  // tracks the modifications of the user
    private CheckBox cbDrogueEvent, cbAltitudeEvent, cbLandingEvent;
    private CheckBox cbBurnoutEvent, cbWarningEvent, cbApogeeAltitude;
    private CheckBox cbLiftOffEvent;
    private ConsoleApplication BT;
    private Button btnTestVoice;
    private TextToSpeech mTTS;
    private Spinner spTelemetryVoice;
    private int nbrVoices = 0;
    private boolean ViewCreated = false;

    /**
     * No-argument constructor, required by Android: the system re-creates fragments with it
     * after a rotation or when the process is restored. The dependencies that used to be
     * passed as constructor parameters are taken from the application object instead.
     */
    public AppConfigTab2Fragment() {
        BT = ConsoleApplication.getInstance();
    }

    public boolean getDrogueEvent() {
        return cbDrogueEvent.isChecked();
    }

    public void setDrogueEvent(boolean value) {
        cbDrogueEvent.setChecked(value);
    }

    public boolean getAltitudeEvent() {
        return cbAltitudeEvent.isChecked();
    }

    public void setAltitudeEvent(boolean value) {
        cbAltitudeEvent.setChecked(value);
    }

    public boolean getLandingEvent() {
        return cbLandingEvent.isChecked();
    }

    public void setLandingEvent(boolean value) {
        cbLandingEvent.setChecked(value);
    }

    public boolean getBurnoutEvent() {
        return cbBurnoutEvent.isChecked();
    }

    public void setBurnoutEvent(boolean value) {
        cbBurnoutEvent.setChecked(value);
    }

    public boolean getWarningEvent() {
        return cbWarningEvent.isChecked();
    }

    public void setWarningEvent(boolean value) {
        cbWarningEvent.setChecked(value);
    }

    public boolean getApogeeAltitude() {
        return cbApogeeAltitude.isChecked();
    }

    public void setApogeeAltitude(boolean value) {
        cbApogeeAltitude.setChecked(value);
    }

    public boolean getLiftOffEvent() {
        return cbLiftOffEvent.isChecked();
    }

    public void setLiftOffEvent(boolean value) {
        cbLiftOffEvent.setChecked(value);
    }

    public void setVoices(String itemsVoices[]) {
        // The voice list arrives after the tab is displayed (text to speech initialisation):
        // filling it is not a modification of the user
        final boolean modifiedBefore = isModified();
        nbrVoices = itemsVoices.length;
        ArrayAdapter<String> adapterVoice = new ArrayAdapter<String>(this.getActivity(), android.R.layout.simple_spinner_dropdown_item, itemsVoices);
        spTelemetryVoice.setAdapter(adapterVoice);
        if (BT.getAppConf().getTelemetryVoice() < nbrVoices)
            spTelemetryVoice.setSelection(BT.getAppConf().getTelemetryVoice());
        if (!modifiedBefore) {
            resetBaseline();
        }
    }

    public void setTelemetryVoice(int value) {
        if (value < nbrVoices)
            this.spTelemetryVoice.setSelection(value);
    }

    public int getTelemetryVoice() {
        return (int) this.spTelemetryVoice.getSelectedItemId();
    }
    public boolean isViewCreated() {
        return ViewCreated;
    }
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        View view = inflater.inflate(R.layout.fragment_app_config_part2, container, false);
        //cbMainEvent = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent1);
        cbDrogueEvent = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent2);
        cbAltitudeEvent = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent3);
        cbLandingEvent = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent4);
        cbBurnoutEvent = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent5);
        cbWarningEvent = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent6);
        cbApogeeAltitude = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent7);
        //cbMainAltitude = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent8);
        cbLiftOffEvent = (CheckBox) view.findViewById(R.id.checkBoxAllowTelemetryEvent9);
        spTelemetryVoice = (Spinner) view.findViewById(R.id.spinnerTelemetryVoice);

        cbDrogueEvent.setChecked(BT.getAppConf().getDrogue_event());

        cbAltitudeEvent.setChecked(BT.getAppConf().getAltitude_event());

        cbLandingEvent.setChecked(BT.getAppConf().getLanding_event());

        cbBurnoutEvent.setChecked(BT.getAppConf().getBurnout_event());

        cbWarningEvent.setChecked(BT.getAppConf().getWarning_event());

        cbApogeeAltitude.setChecked(BT.getAppConf().getApogee_altitude());

        //cbLiftOffEvent
        cbLiftOffEvent.setChecked(BT.getAppConf().getLiftOff_event());

        btnTestVoice = (Button) view.findViewById(R.id.butTestVoice);
        btnTestVoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Read on the UI thread, while the fragment is attached: onInit() is called later
                final String testSentence = getString(R.string.test_voice_sentence);
                final Locale speechLocale = ConsoleApplication.resolveSpeechLocale(
                        ConsoleApplication.readLanguageSetting(requireContext()));
                //init text to speech
                mTTS = new TextToSpeech(getContext(), new TextToSpeech.OnInitListener() {
                    @Override
                    public void onInit(int status) {
                        if (status == TextToSpeech.SUCCESS) {
                            int result = 0;

                            // Voice in the application language (forced in the settings or phone language),
                            // English if that language is not translated
                            result = mTTS.setLanguage(speechLocale);

                            if (BT.getAppConf().getTelemetryVoice() !=-1 ) {
                                Log.d("Voice", BT.getAppConf().getTelemetryVoice()+"");
                                try {
                                    for (Voice tmpVoice : mTTS.getVoices()) {
                                        Log.d("Voice", tmpVoice.getName());
                                        if (tmpVoice.getName().equals(spTelemetryVoice.getSelectedItem().toString())) {
                                            mTTS.setVoice(tmpVoice);
                                            Log.d("Voice", "Found voice");
                                            break;
                                        }
                                    }
                                } catch (Exception e) {
                                    msg(Locale.getDefault().getLanguage());
                                }
                            }
                            mTTS.setPitch(1.0f);
                            mTTS.setSpeechRate(1.0f);
                            // Test sentence in the application language (string resource)
                            mTTS.speak(testSentence, TextToSpeech.QUEUE_FLUSH, null, "testVoice");
                            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                                Log.e("TTS", "Language not supported");
                            } else {
                                //msg(Locale.getDefault().getLanguage());
                            }
                        } else {
                            Log.e("TTS", "Init failed");
                        }
                    }
                });

            }
        });
        ViewCreated = true;
        return view;
    }
    private void msg(String s) {
        Toast.makeText(getContext(), s, Toast.LENGTH_LONG).show();
    }
}
