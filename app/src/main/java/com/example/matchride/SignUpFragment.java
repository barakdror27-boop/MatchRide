package com.example.matchride;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.util.Patterns;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SignUpFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SignUpFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    SignUpListener listener;
    private EditText name, email, phone, password;
    private Spinner spinner;
    private Button btnSuccess;

    public SignUpFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SignUpFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static SignUpFragment newInstance(String param1, String param2) {
        SignUpFragment fragment = new SignUpFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    public void onAttach(Context context){
        super.onAttach(context);
        if (context instanceof SignUpListener) {
            listener = (SignUpListener) context;
        } else {
            throw new RuntimeException(context + "must implement SignUpListner");
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_sign_up, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Button btnGoToLogIn = view.findViewById(R.id.button_register);
        btnGoToLogIn.setOnClickListener(v -> listener.onLogin());
        btnSuccess = view.findViewById(R.id.button_login);
        btnSuccess.setEnabled(false);
        name = view.findViewById(R.id.editText_name);
        email = view.findViewById(R.id.editText_email);
        phone = view.findViewById(R.id.editText_phone);
        password = view.findViewById(R.id.editText_password);
        spinner = view.findViewById(R.id.spinner_options);
        String[] teams = getResources().getStringArray(R.array.teams);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                teams
        ) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }

            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View itemView = super.getView(position, convertView, parent);
                itemView.setAlpha(position == 0 ? 0.6f : 1.0f);
                return itemView;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View itemView = super.getDropDownView(position, convertView, parent);
                itemView.setAlpha(position == 0 ? 0.5f : 1.0f);
                return itemView;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View v, int position, long id) {
                checkFields();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        AuthViewModel authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        authViewModel.getAuthUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                listener.onSignUpSuccess();
            }
        });

        authViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });

        btnSuccess.setOnClickListener(v -> {
            String userName = name.getText().toString().trim();
            String userEmail = email.getText().toString().trim();
            String userPhone = phone.getText().toString().trim();
            String userPassword = password.getText().toString().trim();

            if (userName.isEmpty()) {
                name.setError("יש להזין שם מלא");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
                email.setError("כתובת אימייל לא תקינה");
                return;
            }
            if (!userPhone.matches("^05\\d{8}$")) {
                phone.setError("יש להזין מספר טלפון תקין (05XXXXXXXX)");
                return;
            }
            if (userPassword.length() < 6) {
                password.setError("הסיסמה חייבת להכיל לפחות 6 תווים");
                return;
            }
            if (spinner.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(), "יש לבחור קבוצה", Toast.LENGTH_SHORT).show();
                return;
            }

            String favoriteTeam = spinner.getSelectedItem().toString();
            authViewModel.register(userName, userEmail, userPhone, userPassword, favoriteTeam);
        });
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {

            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                checkFields();
            }
        };
        name.addTextChangedListener(watcher);
        email.addTextChangedListener(watcher);
        phone.addTextChangedListener(watcher);
        password.addTextChangedListener(watcher);
    }

    private void checkFields() {
        boolean allFilled = !name.getText().toString().trim().isEmpty()
                && !email.getText().toString().trim().isEmpty()
                && !phone.getText().toString().trim().isEmpty()
                && !password.getText().toString().trim().isEmpty()
                && spinner.getSelectedItemPosition() != 0;
        btnSuccess.setEnabled(allFilled);
    }
}

interface SignUpListener {
    void onLogin();
    void onSignUpSuccess();
}