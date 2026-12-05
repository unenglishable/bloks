package dev.bloks.beautiful_day_counter.client.config;

import dev.bloks.beautiful_day_counter.client.state.ClientState;
import dev.bloks.beautiful_day_counter.ui.ConfigLayout;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
  private final Screen parent;
  private EditBox labelField;
  private Button toggleHudBtn;
  private Button cornerBtn;
  private Button toastBtn;
  private Button deathClipBtn;
  // Moon feature removed
  private Button saveBtn;
  private Button cancelBtn;
  private final Config config;
  private int scroll = 0;
  private int contentHeight = 0;
  private static final int ROW_SPACING = ConfigLayout.ROW_SPACING;
  private static final int CONTROL_HEIGHT = 20;
  private static final int MARGIN = ConfigLayout.MARGIN;

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Holding parent reference for navigation; not exposed outside")
  public ConfigScreen(Screen parent, Config config) {
    super(Component.translatable("ui.beautiful_day_counter.config.title"));
    this.parent = parent;
    this.config = config;
  }

  @Override
  protected void init() {
    int centerX = this.width / 2;
    int y = this.height / 3;

    // Label input
    // Passing the previous box carries typed text across resize() rebuilds
    EditBox previousField = labelField;
    labelField =
        new EditBox(
            this.font,
            centerX - 100,
            y,
            200,
            20,
            previousField,
            Component.translatable("ui.beautiful_day_counter.label.caption"));
    labelField.setMaxLength(32);
    if (previousField == null) {
      labelField.setValue(config.label);
    }
    // Hint text when empty, similar to Create World "World Name" field
    updateSuggestion();
    labelField.setResponder(s -> updateSuggestion());
    addRenderableWidget(labelField);

    y += 30;
    // Toggle HUD button
    toggleHudBtn =
        Button.builder(
                hudLabel(),
                b -> {
                  config.hudVisible = !config.hudVisible;
                  b.setMessage(hudLabel());
                })
            .bounds(centerX - 100, y, 200, 20)
            .build();
    addRenderableWidget(toggleHudBtn);

    y += 30;
    // Corner selector
    cornerBtn =
        Button.builder(
                cornerLabel(),
                b -> {
                  config.hudCorner = nextCorner(config.hudCorner);
                  b.setMessage(cornerLabel());
                })
            .bounds(centerX - 100, y, 200, 20)
            .build();
    addRenderableWidget(cornerBtn);

    y += 30;
    // Toast toggle (placed after HUD settings to keep them grouped)
    toastBtn =
        Button.builder(
                toastLabel(),
                b -> {
                  config.showToast = !config.showToast;
                  b.setMessage(toastLabel());
                })
            .bounds(centerX - 100, y, 200, 20)
            .build();
    addRenderableWidget(toastBtn);

    y += 30;
    // Death clip toggle
    deathClipBtn =
        Button.builder(
                deathClipLabel(),
                b -> {
                  config.playDeathClip = !config.playDeathClip;
                  b.setMessage(deathClipLabel());
                })
            .bounds(centerX - 100, y, 200, 20)
            .build();
    addRenderableWidget(deathClipBtn);

    y += 30;
    // Moon feature removed
    // Save
    saveBtn =
        Button.builder(
                Component.translatable("ui.beautiful_day_counter.save"),
                b -> {
                  config.label = labelField.getValue();
                  config.save();
                  // Apply to live state
                  var state = ClientState.get();
                  state.setDayLabel(config.label);
                  if (state.isHudVisible() != config.hudVisible) {
                    state.toggleHudVisible();
                  }
                  state.setHudCorner(config.hudCorner);
                  state.setToastEnabled(config.showToast);
                  state.setDeathClipEnabled(config.playDeathClip);
                  // Moon feature removed
                  Minecraft.getInstance().setScreen(parent);
                })
            .bounds(centerX - 100, y, 95, CONTROL_HEIGHT)
            .build();
    addRenderableWidget(saveBtn);

    // Cancel
    cancelBtn =
        Button.builder(
                Component.translatable("ui.beautiful_day_counter.cancel"),
                b -> Minecraft.getInstance().setScreen(parent))
            .bounds(centerX + 5, y, 95, CONTROL_HEIGHT)
            .build();
    addRenderableWidget(cancelBtn);

    // Initial layout (centered if fits; else enable scroll)
    relayout();
  }

  private Component hudLabel() {
    return config.hudVisible
        ? Component.translatable("ui.beautiful_day_counter.hud.visible")
        : Component.translatable("ui.beautiful_day_counter.hud.hidden");
  }

  private Component toastLabel() {
    return config.showToast
        ? Component.translatable("ui.beautiful_day_counter.toast.enabled")
        : Component.translatable("ui.beautiful_day_counter.toast.disabled");
  }

  private Component deathClipLabel() {
    return config.playDeathClip
        ? Component.translatable("ui.beautiful_day_counter.death_clip.enabled")
        : Component.translatable("ui.beautiful_day_counter.death_clip.disabled");
  }

  // Moon feature removed

  private Component cornerLabel() {
    return switch (config.hudCorner.toLowerCase()) {
      case "top_left" -> Component.translatable("ui.beautiful_day_counter.corner.top_left");
      case "top_right" -> Component.translatable("ui.beautiful_day_counter.corner.top_right");
      case "bottom_left" -> Component.translatable("ui.beautiful_day_counter.corner.bottom_left");
      default -> Component.translatable("ui.beautiful_day_counter.corner.bottom_right");
    };
  }

  private String nextCorner(String cur) {
    return switch (cur.toLowerCase()) {
      case "top_left" -> "top_right";
      case "top_right" -> "bottom_right";
      case "bottom_right" -> "bottom_left";
      default -> "top_left";
    };
  }

  private void updateSuggestion() {
    if (labelField == null) {
      return;
    }
    boolean empty = labelField.getValue() == null || labelField.getValue().isEmpty();
    labelField.setSuggestion(
        empty
            ? Component.translatable("ui.beautiful_day_counter.label.suggestion").getString()
            : null);
  }

  @Override
  public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
    // 1.20.1: Screen.render does not draw the background; do it explicitly first
    renderBackground(context);
    super.render(context, mouseX, mouseY, delta);
    if (labelField != null) {
      int lx = labelField.getX();
      int ly = labelField.getY() - 12;
      context.drawString(
          this.font,
          Component.translatable("ui.beautiful_day_counter.label.caption"),
          lx,
          ly,
          0xFFFFFFFF,
          true);
    }
    // Optional simple scrollbar indicator on the right
    int viewport = this.height - 2 * MARGIN;
    if (contentHeight > viewport) {
      float ratio = (float) viewport / (float) contentHeight;
      int barH = Math.max(12, (int) (viewport * ratio));
      int maxScroll = contentHeight - viewport;
      int barY =
          MARGIN
              + (maxScroll == 0
                  ? 0
                  : (int) ((this.scroll / (float) maxScroll) * (viewport - barH)));
      int barX = this.width - 6;
      context.fill(barX, MARGIN, barX + 3, MARGIN + viewport, 0x30000000);
      context.fill(barX, barY, barX + 3, barY + barH, 0x80FFFFFF);
    }
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double verticalAmount) {
    int viewport = this.height - 2 * MARGIN;
    if (contentHeight > viewport) {
      int maxScroll = Math.max(0, contentHeight - viewport);
      // Scroll direction: positive verticalAmount scrolls up (reduce scroll)
      scroll -= (int) (verticalAmount * 12);
      if (scroll < 0) {
        scroll = 0;
      }
      if (scroll > maxScroll) {
        scroll = maxScroll;
      }
      relayout();
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, verticalAmount);
  }

  @Override
  public void resize(Minecraft minecraft, int width, int height) {
    int prevScroll = this.scroll;
    super.resize(minecraft, width, height);
    this.scroll = prevScroll;
    relayout();
  }

  private void relayout() {
    int centerX = this.width / 2;
    // Compute content height using row spacing
    int rows =
        ConfigLayout.rowCount(
            labelField != null,
            toggleHudBtn != null,
            cornerBtn != null,
            toastBtn != null,
            deathClipBtn != null,
            saveBtn != null);
    // + Cancel shares row with Save (same y)
    contentHeight = ConfigLayout.contentHeight(rows);
    if (ConfigLayout.fits(this.height, contentHeight)) {
      scroll = 0;
    }
    int startY = ConfigLayout.startY(this.height, contentHeight, scroll);
    int y = startY;
    if (labelField != null) {
      labelField.setX(centerX - 100);
      labelField.setY(y);
      y += ROW_SPACING;
    }
    if (toggleHudBtn != null) {
      toggleHudBtn.setX(centerX - 100);
      toggleHudBtn.setY(y);
      y += ROW_SPACING;
    }
    if (cornerBtn != null) {
      cornerBtn.setX(centerX - 100);
      cornerBtn.setY(y);
      y += ROW_SPACING;
    }
    if (toastBtn != null) {
      toastBtn.setX(centerX - 100);
      toastBtn.setY(y);
      y += ROW_SPACING;
    }
    if (deathClipBtn != null) {
      deathClipBtn.setX(centerX - 100);
      deathClipBtn.setY(y);
      y += ROW_SPACING;
    }
    // Moon feature removed
    if (saveBtn != null && cancelBtn != null) {
      saveBtn.setX(centerX - 100);
      saveBtn.setY(y);
      cancelBtn.setX(centerX + 5);
      cancelBtn.setY(y);
    }
  }
}
