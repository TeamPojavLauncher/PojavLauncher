package git.artdeell.mojo.fragments;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.game.renderer.RendererCache;
import git.artdeell.mojo.game.renderer.extra.GLESProvider;
import git.artdeell.mojo.utils.plugins.LibraryPlugin;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.multirt.MultiRTUtils;
import git.artdeell.mojo.multirt.RTSpinnerAdapter;
import git.artdeell.mojo.multirt.Runtime;
import git.artdeell.mojo.tasks.mojson.MoJsonExtras;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.utils.profiles.VersionSelectorDialog;
import git.artdeell.mojo.utils.CropperUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InstanceEditorFragment extends Fragment implements CropperUtils.CropperReceiver {
    public static final String TAG = "InstanceEditorFragment";

    private Instance mInstance;
    private SwitchCompat mUseAngleSwitch;
    private View mUseAngleRow;
    private String mSelectedControlLayout;
    private Button mSaveButton, mDeleteButton, mControlSelectButton, mVersionSelectButton;
    private Spinner mDefaultRuntime, mDefaultRenderer, mDefaultBackend;
    private View mBackendLabel, mBackendArrow;
    private EditText mDefaultName, mDefaultJvmArgument;
    private TextView mDefaultVersion, mDefaultControl;
    private ImageView mInstanceIcon;
    private CheckBox mSharedDataCheckbox, mModsCheckCheckbox, mDownloaderCheckbox;
    private int mRecommendedIconSize;
    private final ActivityResultLauncher<?> mCropperLauncher = CropperUtils.registerCropper(this, this);

    private List<String> mRenderNames;
    /** Raw preferredGraphicsBackend values written to options.txt, same order as the spinner */
    private final List<String> mBackendValues = Arrays.asList("default", "vulkan", "opengl");

    public InstanceEditorFragment(){
        super(R.layout.fragment_instance_editor);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Paths, which can be changed
        String value = (String) ExtraCore.consumeValue(ExtraConstants.FILE_SELECTOR);
        if(value != null){
            mSelectedControlLayout = value;
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        bindViews(view);

        RendererCache list = RendererCache.getCompatibleRenderers(view.getContext());
        mRenderNames = list.rendererIds;
        List<String> renderList = new ArrayList<>(list.rendererDisplayNames.length + 1);
        renderList.addAll(Arrays.asList(list.rendererDisplayNames));
        renderList.add(view.getContext().getString(R.string.global_default));
        mDefaultRenderer.setAdapter(new ArrayAdapter<>(view.getContext(), R.layout.item_simple_list_1, renderList));

        // Backend spinner, raw values go to options.txt preferredGraphicsBackend
        List<String> backendNames = Arrays.asList(
                view.getContext().getString(R.string.backend_default),
                view.getContext().getString(R.string.backend_vulkan),
                view.getContext().getString(R.string.backend_opengl));
        mDefaultBackend.setAdapter(new ArrayAdapter<>(view.getContext(), R.layout.item_simple_list_1, backendNames));

        // Set up behaviors
        mSaveButton.setOnClickListener(v -> {
            InstanceIconProvider.dropIcon(mInstance);
            save();
            Tools.backToMainMenu(requireActivity());
        });

        mDeleteButton.setOnClickListener(v -> {
            DeleteConfirmDialogFragment dialogFragment = new DeleteConfirmDialogFragment();
            dialogFragment.show(getChildFragmentManager(), "delete_dialog_confirm");
        });

        View.OnClickListener controlSelectListener = getControlSelectListener();
        mControlSelectButton.setOnClickListener(controlSelectListener);
        mDefaultControl.setOnClickListener(controlSelectListener);

        // Setup the expendable list behavior
        View.OnClickListener versionSelectListener = getVersionSelectListener();
        mVersionSelectButton.setOnClickListener(versionSelectListener);
        mDefaultVersion.setOnClickListener(versionSelectListener);

        // Set up the icon change click listener
        mInstanceIcon.setOnClickListener(v -> {
            // Fill recommended size on click to ge the most up to date data
            mRecommendedIconSize = Math.max(v.getWidth(), v.getHeight());
            CropperUtils.startCropper(mCropperLauncher);
        });

        mSharedDataCheckbox.setOnCheckedChangeListener((v,checked) ->{
            mInstance.sharedData = checked;
            int text = R.string.instance_shared_data_off;
            if(checked) text = R.string.instance_shared_data_on;
            mSharedDataCheckbox.setText(text);
        });

        mModsCheckCheckbox.setOnCheckedChangeListener((v, checked) -> {
            mInstance.disableModsCheck = !checked;
            updateModsCheckText(checked);
        });

        mDownloaderCheckbox.setOnCheckedChangeListener((v, checked) -> {
            mInstance.disableDownloader = !checked;
            updateDownloaderText(checked);
        });

        view.findViewById(R.id.vprof_editor_instance_angle_label).setOnClickListener(v -> mUseAngleSwitch.toggle());

        Instance selectedInstance = Instances.loadSelectedInstance();
        Context context = view.getContext();
        if(selectedInstance == null) {
            Toast.makeText(context, R.string.no_instance, Toast.LENGTH_LONG).show();
            getParentFragmentManager().popBackStack();
        }else {
            loadValues(selectedInstance, context);
        }
    }

    private View.OnClickListener getControlSelectListener() {
        return v -> {
            Bundle bundle = new Bundle(3);
            bundle.putBoolean(FileSelectorFragment.BUNDLE_SELECT_FOLDER, false);
            bundle.putString(FileSelectorFragment.BUNDLE_ROOT_PATH, Tools.CTRLMAP_PATH);

            Tools.swapFragment(requireActivity(),
                    FileSelectorFragment.class, FileSelectorFragment.TAG, bundle);
        };
    }

    private View.OnClickListener getVersionSelectListener() {
        return v -> VersionSelectorDialog.open(v.getContext(), false, (id, snapshot)-> {
            mDefaultVersion.setText(id);
            updateBackendVisibility();
        });
    }

    private static String nullToEmpty(String in) {
        if(in == null) return "";
        return in;
    }

    /** Shows the backend spinner only for versions that can use it */
    private void updateBackendVisibility() {
        String versionId = MoJsonExtras.normalizeVersionId(mDefaultVersion.getText().toString());
        int visibility = Tools.isMcVersionAtLeast(versionId, 26, 2) ? View.VISIBLE : View.GONE;
        mDefaultBackend.setVisibility(visibility);
        mBackendLabel.setVisibility(visibility);
        mBackendArrow.setVisibility(visibility);
    }

    private void loadValues(@NonNull Instance instance, @NonNull Context context){
        mInstance = instance;
        mInstanceIcon.setImageDrawable(
                InstanceIconProvider.fetchIcon(getResources(), instance)
        );

        // Runtime spinner
        List<Runtime> runtimes = MultiRTUtils.getRuntimes();
        int jvmIndex = -1;
        if(instance.selectedRuntime != null) {
            jvmIndex = runtimes.indexOf(new Runtime(instance.selectedRuntime));
        }
        mDefaultRuntime.setAdapter(new RTSpinnerAdapter(context, runtimes));
        if(jvmIndex == -1) jvmIndex = runtimes.size() - 1;
        mDefaultRuntime.setSelection(jvmIndex);

        // Renderer spinner
        int rendererIndex = mRenderNames.indexOf(instance.getLaunchRenderer());
        if(rendererIndex == -1) {
            rendererIndex = mDefaultRenderer.getAdapter().getCount() - 1;
        }
        mDefaultRenderer.setSelection(rendererIndex);

        mDefaultVersion.setText(instance.versionId);
        updateBackendVisibility();
        // Backend spinner
        if(mDefaultBackend.getVisibility() == View.VISIBLE) {
            int backendIndex = mBackendValues.indexOf(instance.backend);
            if(backendIndex == -1) backendIndex = 0;
            mDefaultBackend.setSelection(backendIndex);
        }
        mDefaultJvmArgument.setText(nullToEmpty(instance.jvmArgs));
        mDefaultName.setText(nullToEmpty(instance.name));
        mDefaultControl.setText(mSelectedControlLayout == null ? nullToEmpty(instance.controlLayout) : mSelectedControlLayout);
        mSharedDataCheckbox.setChecked(instance.sharedData);
        mModsCheckCheckbox.setChecked(!instance.disableModsCheck);
        updateModsCheckText(!instance.disableModsCheck);
        mDownloaderCheckbox.setChecked(!instance.disableDownloader);
        updateDownloaderText(!instance.disableDownloader);

        // Show the ANGLE switch only if ANGLE can actually be used (plugin installed).
        // It is independent from the global ANGLE setting and starts out disabled.
        boolean angleAvailable = new GLESProvider.ExternalAngleProvider(
                LibraryPlugin.discoverPlugin(context, LibraryPlugin.ID_ANGLE_PLUGIN)).supported();
        mUseAngleRow.setVisibility(angleAvailable ? View.VISIBLE : View.GONE);
        // The listener is attached after the initial state is set, so loading the values does not store an override
        mUseAngleSwitch.setOnCheckedChangeListener(null);
        mUseAngleSwitch.setChecked(instance.shouldUseAngle());
        mUseAngleSwitch.setOnCheckedChangeListener((button, checked) -> onAngleToggled(button.getContext(), checked));
    }

    private void onAngleToggled(Context context, boolean checked) {
        mInstance.useAngle = checked;
        int message = checked ? R.string.instance_angle_enabled : R.string.instance_angle_disabled;
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    private void bindViews(@NonNull View view){
        mDefaultControl = view.findViewById(R.id.vprof_editor_ctrl_spinner);
        mDefaultRuntime = view.findViewById(R.id.vprof_editor_spinner_runtime);
        mDefaultRenderer = view.findViewById(R.id.vprof_editor_instance_renderer);
        mDefaultVersion = view.findViewById(R.id.vprof_editor_version_spinner);
        mDefaultBackend = view.findViewById(R.id.vprof_editor_backend_spinner);
        mBackendLabel = view.findViewById(R.id.vprof_editor_backend_label);
        mBackendArrow = view.findViewById(R.id.vprof_editor_backend_arrow);
        mUseAngleRow = view.findViewById(R.id.vprof_editor_instance_angle_row);
        mUseAngleSwitch = view.findViewById(R.id.vprof_editor_instance_angle);

        mDefaultName = view.findViewById(R.id.vprof_editor_instance_name);
        mDefaultJvmArgument = view.findViewById(R.id.vprof_editor_jre_args);

        mSaveButton = view.findViewById(R.id.vprof_editor_save_button);
        mDeleteButton = view.findViewById(R.id.vprof_editor_delete_button);
        mControlSelectButton = view.findViewById(R.id.vprof_editor_ctrl_button);
        mVersionSelectButton = view.findViewById(R.id.vprof_editor_version_button);
        mInstanceIcon = view.findViewById(R.id.vprof_editor_instance_icon);
        mSharedDataCheckbox = view.findViewById(R.id.vprof_editor_data_checkbox_container);
        mModsCheckCheckbox = view.findViewById(R.id.vprof_editor_mods_check_checkbox);
        mDownloaderCheckbox = view.findViewById(R.id.vprof_editor_downloader_checkbox);
    }

    private void updateModsCheckText(boolean checked) {
        mModsCheckCheckbox.setText(R.string.enable_mod_check_enable);
    }

    private void updateDownloaderText(boolean checked) {
        mDownloaderCheckbox.setText(R.string.vprof_enable_disable_downloader);
    }

    private void save(){
        //First, check for potential issues in the inputs
        mInstance.versionId = mDefaultVersion.getText().toString();
        mInstance.controlLayout = mDefaultControl.getText().toString();
        mInstance.jvmArgs = mDefaultJvmArgument.getText().toString();

        String newName = mDefaultName.getText().toString();
        if(mInstance.controlLayout.isEmpty()) mInstance.controlLayout = null;
        if(mInstance.jvmArgs.isEmpty()) mInstance.jvmArgs = null;

        Runtime selectedRuntime = (Runtime) mDefaultRuntime.getSelectedItem();
        mInstance.selectedRuntime = (selectedRuntime.name.equals("<Default>") || selectedRuntime.versionString == null)
                ? null : selectedRuntime.name;

        if(mDefaultRenderer.getSelectedItemPosition() == mRenderNames.size()) mInstance.renderer = null;
        else mInstance.renderer = mRenderNames.get(mDefaultRenderer.getSelectedItemPosition());

        if(mDefaultBackend.getVisibility() == View.VISIBLE) {
            int backendIndex = mDefaultBackend.getSelectedItemPosition();
            String rawBackend = (backendIndex >= 0 && backendIndex < mBackendValues.size())
                    ? mBackendValues.get(backendIndex) : "default";
            // "default" is kept after an override so the next launch resets options.txt
            boolean neverSet = "default".equals(rawBackend) && mInstance.backend == null;
            mInstance.backend = neverSet ? null : rawBackend;
        }

        try {
            if(!newName.isEmpty() && !newName.equals(mInstance.name))
                Instances.renameInstanceDirectory(mInstance, newName);
            mInstance.name = newName;
            mInstance.write();
            Toast.makeText(requireContext(), R.string.fragment_instance_saved, Toast.LENGTH_SHORT).show();
        }catch (Exception e) {
            Tools.showErrorRemote(e);
        }
    }

    @Override
    public float getAspectRatio() {
        return 1f;
    }

    @Override
    public int getTargetMaxSide() {
        return mRecommendedIconSize;
    }

    @Override
    public void onCropped(Bitmap contentBitmap) {
        mInstanceIcon.setImageBitmap(contentBitmap);
        Log.i("bitmap", "w="+contentBitmap.getWidth() +" h="+contentBitmap.getHeight());
        try {
            mInstance.encodeNewIcon(contentBitmap);
        }catch (IOException e) {
            Tools.showErrorRemote(e);
        }
    }

    @Override
    public void onFailed(Exception exception) {
        Tools.showErrorRemote(exception);
    }
}
