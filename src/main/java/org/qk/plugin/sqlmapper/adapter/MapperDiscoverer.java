package org.qk.plugin.sqlmapper.adapter;

import static org.qk.plugin.sqlmapper.CommonConstants.PLUGIN_NAME;

import com.intellij.java.library.JavaLibraryModificationTracker;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Key;
import com.intellij.psi.util.CachedValue;
import com.intellij.psi.util.CachedValueProvider;
import com.intellij.psi.util.CachedValuesManager;
import com.intellij.psi.util.PsiModificationTracker;
import com.intellij.spring.model.CommonSpringBean;
import com.intellij.spring.model.custom.CustomModuleComponentsDiscoverer;
import com.intellij.spring.model.jam.stereotype.CustomSpringComponent;
import java.util.Collection;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;
import org.qk.plugin.sqlmapper.ui.MapperConfig;
import org.qk.plugin.sqlmapper.util.JavaClassUtils;

/**
 * Register mapper classes to be managed as Spring Beans
 *
 * @author Kun Qian
 * @date 2025/11/18 18:57
 */
public class MapperDiscoverer extends CustomModuleComponentsDiscoverer {
  private static final Key<CachedValue<Collection<CommonSpringBean>>> CACHE_KEY =
      Key.create("SQL_MAPPER_BEAN_DISCOVERER_CACHE");

  @Override
  public @NotNull Collection<CommonSpringBean> getCustomComponents(@NotNull Module module) {
    Project project = module.getProject();

    CachedValue<Collection<CommonSpringBean>> cachedValue = project.getUserData(CACHE_KEY);
    if (cachedValue == null) {
      cachedValue =
          CachedValuesManager.getManager(project)
              .createCachedValue(
                  () -> {
                    Collection<CommonSpringBean> beans =
                        JavaClassUtils.findAllClasses(module).stream()
                            .map(CustomSpringComponent::new)
                            .collect(Collectors.toList());
                    return CachedValueProvider.Result.create(
                        beans,
                        JavaLibraryModificationTracker.getInstance(project),
                        PsiModificationTracker.MODIFICATION_COUNT,
                        MapperConfig.getInstance(project));
                  },
                  false);
      project.putUserData(CACHE_KEY, cachedValue);
    }
    return cachedValue.getValue();
  }

  @Override
  public @NotNull String getProviderName() {
    return PLUGIN_NAME;
  }

  @Override
  public Object[] getDependencies(@NotNull Module module) {
    return new Object[0];
  }
}
