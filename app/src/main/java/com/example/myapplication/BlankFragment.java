package com.example.myapplication;

import android.os.Bundle;

import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class BlankFragment extends Fragment {

    private AppCompatButton button1;

    private AppCompatButton button2;

    private AppCompatButton button3;

    private int k = 0;

    private boolean isFirsttime = true;
    private final Object lock = new Object();
    private boolean isPaused = false;

    Thread thread;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Thread thread = new Thread() {
            int b = 0;
            @Override
            public void run() {
                while (true){
                    synchronized (lock) {
                        while (isPaused) {
                            try {
                                lock.wait();
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                    try {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                    if(b == 1) {
                                        Navigation.findNavController(requireActivity(), R.id.mainFragment).navigate(R.id.blue_fragment);
                                        b = 0;
                                    }else {
                                        b = 1;
                                        Navigation.findNavController(requireActivity(), R.id.mainFragment).navigate(R.id.red_fragment);
                                    }
                            });
                        }


                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        };
        View view = inflater.inflate(R.layout.fragment_blank, container, false);
        button1 = view.findViewById(R.id.appCompatButton3);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(requireActivity(), R.id.mainFragment).navigate(R.id.red_fragment);
                isPaused = true;
            }
        });

        button2 = view.findViewById(R.id.appCompatButton1);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(requireActivity(), R.id.mainFragment).navigate(R.id.blue_fragment);
                isPaused = true;
            }
        });

        button3 = view.findViewById(R.id.appCompatButton2);
        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(k == 0){
                    k = 1;
                    if(isFirsttime){
                        thread.start();
                        isFirsttime = false;
                    }
                    synchronized (lock) {
                        isPaused = false;
                        lock.notify();
                    }

                }else {
                    k = 0;
                    isPaused = true;
                }

            }
        });
        return view;
    }
}