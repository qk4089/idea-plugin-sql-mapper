package org.qk.plugin.sqlmapper.ui;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.ModificationTracker;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * MapperConfig
 *
 * @author Kun Qian
 * @date 2025/9/23 19:04
 */
@State(name = "MapperConfig", storages = @Storage("sql-mapper.xml"))
public class MapperConfig implements PersistentStateComponent<MapperConfig>, Serializable, ModificationTracker {
  private final AtomicLong modificationCount = new AtomicLong();

  private @NotNull List<String> pathPrefix = new ArrayList<>();
  @NotNull
  public List<String> getPathPrefix() {
    return pathPrefix;
  }

  public void setPathPrefix(@NotNull List<String> pathPrefix) {
    this.pathPrefix = pathPrefix;
    modificationCount.incrementAndGet();
  }

  public static MapperConfig getInstance(@NotNull Project project) {
    return project.getService(MapperConfig.class);
  }

  @Override
  public @Nullable MapperConfig getState() {
    return this;
  }

  @Override
  public void loadState(@NotNull MapperConfig state) {
    this.pathPrefix = new ArrayList<>(state.getPathPrefix());
  }

  @Override
  public long getModificationCount() {
    return modificationCount.get();
  }
}
