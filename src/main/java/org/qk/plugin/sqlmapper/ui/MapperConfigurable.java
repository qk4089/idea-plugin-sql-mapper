package org.qk.plugin.sqlmapper.ui;

import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.options.SearchableConfigurable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.NlsContexts;
import com.intellij.ui.components.JBPanelWithEmptyText;
import javax.swing.*;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.qk.plugin.sqlmapper.CommonConstants;

/**
 * MapperConfigurable
 *
 * @author Kun Qian
 * @date 2025/9/23 19:58
 */
public class MapperConfigurable implements SearchableConfigurable {
  private final Project project;
  private final MapperConfig config;

  private MapperConfigForm configForm;

  public MapperConfigurable(@NotNull Project project) {
    this.project = project;
    this.config = MapperConfig.getInstance(project);
  }

  @Override
  public @NotNull @NonNls String getId() {
    return CommonConstants.PLUGIN_ID;
  }

  @Override
  public @NlsContexts.ConfigurableName String getDisplayName() {
    return CommonConstants.PLUGIN_NAME;
  }

  @Override
  public @Nullable JComponent createComponent() {
    if (project.isDefault()) {
      return new JBPanelWithEmptyText().withEmptyText("This setting is not available for default projects.");
    } else {
      if (configForm == null) {
        configForm = new MapperConfigForm(config);
      }
      return configForm.main;
    }
  }

  @Override
  public boolean isModified() {
    return configForm != null && configForm.isModified(config);
  }

  @Override
  public void apply() throws ConfigurationException {
    if (configForm != null) {
      configForm.apply(config);
    }
  }

  @Override
  public void disposeUIResources() {
    configForm = null;
  }
}
