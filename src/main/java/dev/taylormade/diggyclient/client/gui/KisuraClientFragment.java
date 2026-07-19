package dev.taylormade.diggyclient.client.gui;

import dev.taylormade.diggyclient.client.feature.ClientFeature;
import dev.taylormade.diggyclient.client.feature.FeatureCategory;
import dev.taylormade.diggyclient.client.feature.FeatureManager;
import icyllis.modernui.R;
import icyllis.modernui.annotation.NonNull;
import icyllis.modernui.annotation.Nullable;
import icyllis.modernui.core.Context;
import icyllis.modernui.fragment.Fragment;
import icyllis.modernui.graphics.drawable.ShapeDrawable;
import icyllis.modernui.mc.ScreenCallback;
import icyllis.modernui.text.Editable;
import icyllis.modernui.text.TextWatcher;
import icyllis.modernui.util.ColorStateList;
import icyllis.modernui.util.DataSet;
import icyllis.modernui.util.StateSet;
import icyllis.modernui.view.Gravity;
import icyllis.modernui.view.KeyEvent;
import icyllis.modernui.view.LayoutInflater;
import icyllis.modernui.view.MeasureSpec;
import icyllis.modernui.view.View;
import icyllis.modernui.view.ViewGroup;
import icyllis.modernui.widget.Button;
import icyllis.modernui.widget.EditText;
import icyllis.modernui.widget.FrameLayout;
import icyllis.modernui.widget.HorizontalScrollView;
import icyllis.modernui.widget.LinearLayout;
import icyllis.modernui.widget.ScrollView;
import icyllis.modernui.widget.SeekBar;
import icyllis.modernui.widget.Switch;
import icyllis.modernui.widget.TextView;
import net.minecraft.client.Minecraft;

import java.util.Locale;

import static icyllis.modernui.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static icyllis.modernui.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/**
 * Native Modern UI implementation of the Kisura client menu.
 *
 * <p>Every panel, pill, button, text field, slider and switch is a Modern UI
 * view backed by anti-aliased Canvas drawing. No Minecraft one-pixel fill loops
 * are used for rounded shapes.</p>
 */
public final class KisuraClientFragment extends Fragment implements ScreenCallback {
    private static final int IVORY = 0xFFF4EFE5;
    private static final int PAPER = 0xFAFAF6EE;
    private static final int PAPER_SOFT = 0xFFF0E9DC;
    private static final int PAPER_HOVER = 0xFFFFFBF5;
    private static final int INK = 0xFF211E1A;
    private static final int INK_SOFT = 0xFF50483F;
    private static final int MUTED = 0xFF7E7469;
    private static final int BORDER = 0xFFBDB1A3;
    private static final int BORDER_SOFT = 0x70BDB1A3;
    private static final int VERMILION = 0xFFC73529;
    private static final int VERMILION_DARK = 0xFF9F281F;
    private static final int VERMILION_SOFT = 0x22C73529;
    private static final int ENABLED = 0xFF287B61;
    private static final int DISABLED = 0xFFAAA198;

    private DiggyClientScreen host;
    private EditText searchField;
    private TextView moduleCategoryTitle;
    private TextView moduleCategoryMarker;
    private LinearLayout moduleList;
    private LinearLayout detailContent;
    private FrameLayout settingsDrawer;
    private ClientFeature selectedFeature = FeatureManager.all().isEmpty() ? null : FeatureManager.all().getFirst();
    private FeatureCategory selectedCategory = FeatureCategory.PLAYER;

    void attachHost(DiggyClientScreen host) {
        this.host = host;
    }

    boolean isSearchFocused() {
        return searchField != null && searchField.isFocused();
    }

    @Override
    public boolean hasDefaultBackground() {
        return false;
    }

    @Override
    public boolean shouldBlurBackground() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isBackKey(int keyCode, @NonNull KeyEvent event) {
        if (keyCode == KeyEvent.KEY_U && !isSearchFocused()) {
            return true;
        }
        return ScreenCallback.super.isBackKey(keyCode, event);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable DataSet savedInstanceState) {
        Context context = requireContext();
        FrameLayout root = new FrameLayout(context);

        MaxWidthLinearLayout navigation = createNavigation(context);
        FrameLayout.LayoutParams navigationParams = new FrameLayout.LayoutParams(MATCH_PARENT, root.dp(68));
        navigationParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        navigationParams.setMargins(root.dp(28), root.dp(20), root.dp(28), 0);
        root.addView(navigation, navigationParams);

        MaxWidthLinearLayout body = createBody(context);
        FrameLayout.LayoutParams bodyParams = new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT);
        bodyParams.gravity = Gravity.CENTER_HORIZONTAL;
        bodyParams.setMargins(root.dp(28), root.dp(108), root.dp(28), root.dp(42));
        root.addView(body, bodyParams);

        View footer = createFooter(context);
        FrameLayout.LayoutParams footerParams = new FrameLayout.LayoutParams(MATCH_PARENT, root.dp(28));
        footerParams.gravity = Gravity.BOTTOM;
        footerParams.setMargins(root.dp(34), 0, root.dp(34), root.dp(8));
        root.addView(footer, footerParams);

        settingsDrawer = createSettingsDrawer(context);
        settingsDrawer.setVisibility(View.GONE);
        FrameLayout.LayoutParams drawerParams = new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT);
        drawerParams.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        drawerParams.setMargins(root.dp(28), root.dp(112), root.dp(28), root.dp(48));
        root.addView(settingsDrawer, drawerParams);

        rebuildModules();
        rebuildDetails();
        return root;
    }

    private MaxWidthLinearLayout createNavigation(Context context) {
        MaxWidthLinearLayout header = new MaxWidthLinearLayout(context, 1460);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(header.dp(16), header.dp(10), header.dp(12), header.dp(10));
        header.setBackground(shape(header, PAPER, 18, 1, BORDER));
        header.setElevation(header.dp(9));

        TextView mark = text(context, "K", 18, IVORY, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(shape(mark, VERMILION, 14, 0, 0));
        header.addView(mark, new LinearLayout.LayoutParams(header.dp(36), header.dp(36)));

        LinearLayout titleBlock = new LinearLayout(context);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        titleBlock.setGravity(Gravity.CENTER_VERTICAL);
        titleBlock.addView(text(context, "KISURA", 17, INK, true));
        titleBlock.addView(text(context, "CLIENT / LOCAL", 10, MUTED, false));
        header.addView(titleBlock, marginParams(header.dp(150), WRAP_CONTENT, 11, 0, 10, 0, header));

        HorizontalScrollView categories = new HorizontalScrollView(context);
        categories.setHorizontalScrollBarEnabled(false);
        LinearLayout pills = new LinearLayout(context);
        pills.setOrientation(LinearLayout.HORIZONTAL);
        pills.setGravity(Gravity.CENTER_VERTICAL);
        for (FeatureCategory category : FeatureCategory.values()) {
            pills.addView(categoryButton(context, category.label(), category));
        }
        categories.addView(pills, new ScrollView.LayoutParams(WRAP_CONTENT, MATCH_PARENT));
        header.addView(categories, new LinearLayout.LayoutParams(0, MATCH_PARENT, 1));

        TextView version = text(context, "v0.1", 10, MUTED, false);
        version.setGravity(Gravity.CENTER);
        header.addView(version, marginParams(header.dp(48), header.dp(30), 0, 0, 6, 0, header));

        Button settings = button(context, "Settings", false);
        settings.setOnClickListener(v -> toggleSettings());
        header.addView(settings, marginParams(header.dp(92), header.dp(34), 0, 0, 7, 0, header));

        Button close = button(context, "×", false);
        close.setTextSize(18);
        close.setOnClickListener(v -> closeScreen());
        header.addView(close, new LinearLayout.LayoutParams(header.dp(38), header.dp(34)));
        return header;
    }

    private Button categoryButton(Context context, String label, FeatureCategory category) {
        boolean selected = selectedCategory == category;
        Button button = button(context, label, selected);
        button.setTag(category == null ? "overview" : category);
        button.setOnClickListener(v -> {
            selectedCategory = category;
            selectedFeature = FeatureManager.all().stream()
                .filter(feature -> feature.category() == category)
                .findFirst()
                .orElse(null);
            if (moduleCategoryTitle != null) {
                moduleCategoryTitle.setText(category.label());
            }
            if (moduleCategoryMarker != null) {
                moduleCategoryMarker.setText(category.marker());
            }
            ViewGroup parent = (ViewGroup) v.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child instanceof Button pill) {
                    boolean active = category.equals(pill.getTag());
                    styleButton(pill, active);
                }
            }
            rebuildModules();
            rebuildDetails();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(WRAP_CONTENT, MATCH_PARENT);
        params.setMargins(button.dp(2), 0, button.dp(2), 0);
        button.setLayoutParams(params);
        return button;
    }

    private MaxWidthLinearLayout createBody(Context context) {
        MaxWidthLinearLayout body = new MaxWidthLinearLayout(context, 1120, 650);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setBaselineAligned(false);

        body.addView(createModulePanel(context), weightedPanel(body, 0.88f, 0, 0, 10, 0));
        body.addView(createDetailPanel(context), weightedPanel(body, 1.32f, 10, 0, 0, 0));
        return body;
    }

    private View createModulePanel(Context context) {
        LinearLayout panel = panel(context);
        LinearLayout heading = new LinearLayout(context);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        moduleCategoryTitle = text(context,
            selectedCategory == null ? "Modules" : selectedCategory.label(), 15, INK, true);
        heading.addView(moduleCategoryTitle, new LinearLayout.LayoutParams(0, MATCH_PARENT, 1));
        moduleCategoryMarker = text(context, selectedCategory == null ? "✦" : selectedCategory.marker(), 15,
            VERMILION, false);
        heading.addView(moduleCategoryMarker);
        panel.addView(heading, new LinearLayout.LayoutParams(MATCH_PARENT, panel.dp(34)));

        searchField = new EditText(context);
        searchField.setSingleLine(true);
        searchField.setHint("Search modules…");
        searchField.setTextSize(12);
        searchField.setTextColor(INK);
        searchField.setHintTextColor(MUTED);
        searchField.setPadding(panel.dp(12), 0, panel.dp(12), 0);
        searchField.setBackground(shape(searchField, IVORY, 10, 1, BORDER_SOFT));
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                rebuildModules();
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });
        panel.addView(searchField, marginParams(MATCH_PARENT, panel.dp(42), 0, 2, 0, 0, panel));

        moduleList = new LinearLayout(context);
        moduleList.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.addView(moduleList, new ScrollView.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        panel.addView(scroll, marginParams(MATCH_PARENT, 0, 0, 9, 0, 0, panel, 1));
        return panel;
    }

    private View createDetailPanel(Context context) {
        LinearLayout panel = panel(context);
        detailContent = new LinearLayout(context);
        detailContent.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.addView(detailContent, new ScrollView.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        panel.addView(scroll, new LinearLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        return panel;
    }

    private View createFooter(Context context) {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.addView(text(context, "U", 11, VERMILION, true));
        footer.addView(text(context, "  open / close", 10, MUTED, false));
        TextView safe = text(context, "SAFE LOCAL UTILITIES", 10, MUTED, false);
        safe.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.addView(safe, new LinearLayout.LayoutParams(0, MATCH_PARENT, 1));
        return footer;
    }

    private FrameLayout createSettingsDrawer(Context context) {
        MaxSizeFrameLayout drawer = new MaxSizeFrameLayout(context, 650, 490);
        drawer.setBackground(shape(drawer, 0xFFFAF6EE, 22, 1, BORDER));
        drawer.setElevation(drawer.dp(24));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(content.dp(18), content.dp(16), content.dp(18), content.dp(16));

        LinearLayout heading = new LinearLayout(context);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(text(context, "Interface settings", 17, INK, true),
            new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
        Button close = button(context, "×", false);
        close.setTextSize(18);
        close.setOnClickListener(v -> toggleSettings());
        heading.addView(close, new LinearLayout.LayoutParams(heading.dp(38), heading.dp(34)));
        content.addView(heading, new LinearLayout.LayoutParams(MATCH_PARENT, heading.dp(42)));
        content.addView(text(context, "Kisura interface · Modern UI", 10, VERMILION, true));

        LinearLayout workspace = new LinearLayout(context);
        workspace.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout sections = new LinearLayout(context);
        sections.setOrientation(LinearLayout.VERTICAL);
        sections.setPadding(0, sections.dp(8), sections.dp(12), 0);
        String[] names = {"General", "Appearance", "Theme", "Accent", "UI Scale", "Transparency",
            "Animations", "Keybinds", "Profiles", "Performance", "About"};
        for (int i = 0; i < names.length; i++) {
            Button section = button(context, names[i], i == 0);
            section.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            section.setClickable(false);
            sections.addView(section, new LinearLayout.LayoutParams(MATCH_PARENT, sections.dp(34)));
        }
        workspace.addView(sections, new LinearLayout.LayoutParams(workspace.dp(170), MATCH_PARENT));

        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setPadding(controls.dp(14), controls.dp(8), 0, 0);
        controls.addView(text(context, "General", 15, INK, true));
        controls.addView(settingSwitch(context, "Interface animations", ClientUiSettings.animations(), checked -> {
            if (checked != ClientUiSettings.animations()) {
                ClientUiSettings.toggleAnimations();
            }
        }), marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 12, 0, 0, controls));

        controls.addView(settingSlider(context, "Panel opacity", 72, 100,
            ClientUiSettings.panelOpacity(), ClientUiSettings::setPanelOpacity),
            marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 10, 0, 0, controls));
        controls.addView(settingSlider(context, "UI scale", 85, 115,
            ClientUiSettings.uiScale(), ClientUiSettings::setUiScale),
            marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 10, 0, 0, controls));

        LinearLayout note = card(context);
        note.addView(text(context, "MODERN UI RENDERER", 10, MUTED, true));
        note.addView(text(context,
            "Switches, sliders, buttons, text fields and rounded cards now render through Modern UI's anti-aliased Canvas.",
            11, INK_SOFT, false), marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 7, 0, 0, note));
        controls.addView(note, marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 14, 0, 0, controls));

        workspace.addView(controls, new LinearLayout.LayoutParams(0, MATCH_PARENT, 1));
        content.addView(workspace, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1));

        drawer.addView(content, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        return drawer;
    }

    private View settingSwitch(Context context, String label, boolean checked,
                               java.util.function.Consumer<Boolean> changed) {
        LinearLayout row = card(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text(context, label, 12, INK, false), new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
        Switch toggle = modernSwitch(context, checked);
        toggle.setOnCheckedChangeListener((button, enabled) -> changed.accept(enabled));
        row.addView(toggle, new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        return row;
    }

    private View settingSlider(Context context, String label, int min, int max, int value,
                               java.util.function.IntConsumer changed) {
        LinearLayout card = card(context);
        TextView valueLabel = text(context, label + "  " + value + "%", 11, INK, false);
        card.addView(valueLabel);
        SeekBar seek = new SeekBar(context);
        seek.setMax(max - min);
        seek.setProgress(value - min);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int current = min + progress;
                valueLabel.setText(label + "  " + current + "%");
                changed.accept(current);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        card.addView(seek, marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 5, 0, 0, card));
        return card;
    }

    private void rebuildModules() {
        if (moduleList == null) {
            return;
        }
        moduleList.removeAllViews();
        String query = searchField == null ? "" : searchField.getText().toString().strip().toLowerCase(Locale.ROOT);
        for (ClientFeature feature : FeatureManager.all()) {
            if (selectedCategory != null && feature.category() != selectedCategory) {
                continue;
            }
            if (!query.isEmpty() && !feature.name().toLowerCase(Locale.ROOT).contains(query)
                && !feature.description().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            moduleList.addView(createModuleRow(feature),
                marginParams(MATCH_PARENT, moduleList.dp(66), 0, 0, 0, 8, moduleList));
        }
        if (moduleList.getChildCount() == 0) {
            TextView empty = text(requireContext(), "No modules in this view", 11, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            moduleList.addView(empty, new LinearLayout.LayoutParams(MATCH_PARENT, moduleList.dp(84)));
        }
    }

    private View createModuleRow(ClientFeature feature) {
        Context context = requireContext();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(row.dp(10), row.dp(8), row.dp(10), row.dp(8));
        styleModuleRow(row, feature == selectedFeature);

        TextView icon = text(context, feature.category().marker(), 15, VERMILION, false);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(icon, VERMILION_SOFT, 10, 0, 0));
        row.addView(icon, new LinearLayout.LayoutParams(row.dp(40), row.dp(40)));

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        labels.addView(text(context, feature.name(), 13, INK, false));
        labels.addView(text(context, feature.category().label() + "  /  [" + feature.keyLabel() + "]", 10, MUTED, false));
        row.addView(labels, marginParams(0, MATCH_PARENT, 10, 0, 5, 0, row, 1));

        Switch toggle = modernSwitch(context, feature.isEnabled());
        toggle.setOnCheckedChangeListener((button, enabled) -> {
            feature.setEnabled(enabled);
            rebuildDetails();
        });
        row.addView(toggle, new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        row.setOnClickListener(v -> {
            selectedFeature = feature;
            rebuildModules();
            rebuildDetails();
        });
        return row;
    }

    private void rebuildDetails() {
        if (detailContent == null) {
            return;
        }
        detailContent.removeAllViews();
        if (selectedFeature == null) {
            detailContent.addView(text(requireContext(), "Select a module", 14, MUTED, false));
            return;
        }

        Context context = requireContext();
        LinearLayout heading = new LinearLayout(context);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text(context, selectedFeature.category().marker(), 18, VERMILION, false);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(icon, VERMILION_SOFT, 12, 0, 0));
        heading.addView(icon, new LinearLayout.LayoutParams(heading.dp(48), heading.dp(48)));
        LinearLayout names = new LinearLayout(context);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setGravity(Gravity.CENTER_VERTICAL);
        names.addView(text(context, selectedFeature.name(), 17, INK, true));
        names.addView(text(context, selectedFeature.category().label() + " module", 10, MUTED, false));
        heading.addView(names, marginParams(0, MATCH_PARENT, 12, 0, 0, 0, heading, 1));
        Switch toggle = modernSwitch(context, selectedFeature.isEnabled());
        toggle.setOnCheckedChangeListener((button, enabled) -> {
            selectedFeature.setEnabled(enabled);
            rebuildModules();
            rebuildDetails();
        });
        heading.addView(toggle, new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        detailContent.addView(heading, new LinearLayout.LayoutParams(MATCH_PARENT, detailContent.dp(58)));

        detailContent.addView(sectionTitle(context, "ABOUT"), marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 15, 0, 7, detailContent));
        LinearLayout about = card(context);
        about.addView(text(context, selectedFeature.description(), 12, INK_SOFT, false));
        detailContent.addView(about, new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

        detailContent.addView(sectionTitle(context, "MODULE STATUS"), marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 16, 0, 7, detailContent));
        LinearLayout status = card(context);
        status.setOrientation(LinearLayout.HORIZONTAL);
        TextView state = text(context, selectedFeature.isEnabled() ? "●  Enabled" : "●  Disabled", 12,
            selectedFeature.isEnabled() ? ENABLED : MUTED, true);
        status.addView(state, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
        status.addView(text(context, "Local world only", 10, MUTED, false));
        detailContent.addView(status, new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

        LinearLayout facts = new LinearLayout(context);
        facts.setOrientation(LinearLayout.HORIZONTAL);
        facts.addView(factCard(context, "KEYBIND", "[ " + selectedFeature.keyLabel() + " ]"),
            weightedPanel(facts, 1, 0, 12, 6, 0));
        facts.addView(factCard(context, "SCOPE", "Singleplayer"), weightedPanel(facts, 1, 6, 12, 0, 0));
        detailContent.addView(facts, new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));

        TextView hint = text(context, "Use the native switch to toggle this module", 11, MUTED, false);
        hint.setPadding(hint.dp(12), hint.dp(12), hint.dp(12), hint.dp(12));
        hint.setBackground(shape(hint, 0xFFF7F1E6, 12, 1, BORDER_SOFT));
        detailContent.addView(hint, marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 12, 0, 0, detailContent));
    }

    private View factCard(Context context, String label, String value) {
        LinearLayout card = card(context);
        card.addView(text(context, label, 10, MUTED, true));
        card.addView(text(context, value, 12, VERMILION, false),
            marginParams(MATCH_PARENT, WRAP_CONTENT, 0, 5, 0, 0, card));
        return card;
    }

    private LinearLayout panel(Context context) {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(panel.dp(12), panel.dp(12), panel.dp(12), panel.dp(12));
        panel.setBackground(shape(panel, 0xF7FAF6EE, 16, 1, BORDER_SOFT));
        return panel;
    }

    private LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(card.dp(12), card.dp(11), card.dp(12), card.dp(11));
        card.setBackground(shape(card, PAPER_SOFT, 12, 1, BORDER_SOFT));
        return card;
    }

    private TextView sectionTitle(Context context, String label) {
        return text(context, label, 10, MUTED, true);
    }

    private TextView text(Context context, String value, float size, int color, boolean strong) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (strong) {
            text.setTextStyle(1);
        }
        return text;
    }

    private Button button(Context context, String label, boolean selected) {
        Button button = new Button(context);
        button.setText(label);
        button.setTextSize(11);
        button.setMinWidth(0);
        button.setPadding(button.dp(14), 0, button.dp(14), 0);
        button.setForeground(null);
        button.setStateListAnimator(null);
        styleButton(button, selected);
        return button;
    }

    private void styleButton(Button button, boolean selected) {
        button.setTextColor(selected ? IVORY : INK_SOFT);
        button.setBackground(selected
            ? shape(button, VERMILION, 12, 0, 0)
            : shape(button, PAPER, 12, 1, BORDER_SOFT));
    }

    private void styleModuleRow(View row, boolean selected) {
        row.setBackground(selected
            ? shape(row, 0xFFF2DDD2, 13, 1, VERMILION)
            : shape(row, PAPER_SOFT, 13, 1, BORDER_SOFT));
    }

    private Switch modernSwitch(Context context, boolean checked) {
        Switch toggle = new Switch(context);
        ColorStateList trackColors = new ColorStateList(
            new int[][]{new int[]{R.attr.state_checked}, StateSet.WILD_CARD},
            new int[]{VERMILION, DISABLED}
        );
        toggle.setTrackTintList(trackColors);
        toggle.setChecked(checked);
        return toggle;
    }

    private void toggleSettings() {
        if (settingsDrawer == null) {
            return;
        }
        settingsDrawer.setVisibility(settingsDrawer.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    private void closeScreen() {
        if (host != null) {
            host.requestClose();
        } else {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> minecraft.setScreen(null));
        }
    }

    private ShapeDrawable shape(View anchor, int color, float radiusDp, float strokeDp, int strokeColor) {
        ShapeDrawable drawable = new ShapeDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(anchor.dp(radiusDp));
        if (strokeDp > 0) {
            drawable.setStroke(Math.max(1, anchor.dp(strokeDp)), strokeColor);
        }
        return drawable;
    }

    private LinearLayout.LayoutParams weightedPanel(View anchor, float weight,
                                                     int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, MATCH_PARENT, weight);
        params.setMargins(anchor.dp(left), anchor.dp(top), anchor.dp(right), anchor.dp(bottom));
        return params;
    }

    private LinearLayout.LayoutParams marginParams(int width, int height,
                                                   int left, int top, int right, int bottom, View anchor) {
        return marginParams(width, height, left, top, right, bottom, anchor, 0);
    }

    private LinearLayout.LayoutParams marginParams(int width, int height,
                                                   int left, int top, int right, int bottom,
                                                   View anchor, float weight) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height, weight);
        params.setMargins(anchor.dp(left), anchor.dp(top), anchor.dp(right), anchor.dp(bottom));
        return params;
    }

    private static final class MaxWidthLinearLayout extends LinearLayout {
        private final int maxWidthDp;
        private final int maxHeightDp;

        private MaxWidthLinearLayout(Context context, int maxWidthDp) {
            this(context, maxWidthDp, 0);
        }

        private MaxWidthLinearLayout(Context context, int maxWidthDp, int maxHeightDp) {
            super(context);
            this.maxWidthDp = maxWidthDp;
            this.maxHeightDp = maxHeightDp;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxWidth = dp(maxWidthDp);
            int width = Math.min(MeasureSpec.getSize(widthMeasureSpec), maxWidth);
            int constrainedHeightSpec = heightMeasureSpec;
            if (maxHeightDp > 0) {
                int height = Math.min(MeasureSpec.getSize(heightMeasureSpec), dp(maxHeightDp));
                constrainedHeightSpec = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
            }
            super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), constrainedHeightSpec);
        }
    }

    private static final class MaxSizeFrameLayout extends FrameLayout {
        private final int maxWidthDp;
        private final int maxHeightDp;

        private MaxSizeFrameLayout(Context context, int maxWidthDp, int maxHeightDp) {
            super(context);
            this.maxWidthDp = maxWidthDp;
            this.maxHeightDp = maxHeightDp;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = Math.min(MeasureSpec.getSize(widthMeasureSpec), dp(maxWidthDp));
            int height = Math.min(MeasureSpec.getSize(heightMeasureSpec), dp(maxHeightDp));
            super.onMeasure(
                MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
            );
        }
    }
}
