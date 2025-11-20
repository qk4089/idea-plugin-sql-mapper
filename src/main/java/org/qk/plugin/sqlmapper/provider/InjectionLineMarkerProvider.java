package org.qk.plugin.sqlmapper.provider;

import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerProvider;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.openapi.util.IconLoader;
import com.intellij.psi.*;
import com.intellij.psi.impl.source.PsiClassReferenceType;
import com.intellij.psi.util.PsiTypesUtil;
import com.intellij.spring.SpringManager;
import com.intellij.spring.facet.SpringFacet;
import java.util.Collection;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.qk.plugin.sqlmapper.CommonConstants;
import org.qk.plugin.sqlmapper.provider.extensions.SafeNavigationGutterIconBuilder;
import org.qk.plugin.sqlmapper.util.JavaClassUtils;

/**
 * InjectionLineMarkerProvider
 *
 * @author Kun Qian
 * @date 2025/10/23 18:38
 */
@SuppressWarnings("all")
public class InjectionLineMarkerProvider extends RelatedItemLineMarkerProvider {
  private static final Set<String> INJECTION_ANNOTATIONS =
      Set.of(
          "org.springframework.beans.factory.annotation.Autowired",
          "jakarta.annotation.Resource",
          "javax.annotation.Resource");

  @Override
  public void collectNavigationMarkers(@NotNull PsiElement element, @NotNull Collection<? super RelatedItemLineMarkerInfo<?>> result) {
    if (!(element instanceof PsiField psiField) || !isTargetField(psiField)) {
      return;
    }
    Module module = ModuleUtilCore.findModuleForPsiElement(element);
    if (module != null && isSpringProject(module)) {
      return;
    }

    if (JavaClassUtils.isMapperClass(PsiTypesUtil.getPsiClass(psiField.getType()))) {
      result.add(
          SafeNavigationGutterIconBuilder.create(IconLoader.getIcon("/icons/dependencies.svg", CommonConstants.class))
              .setAlignment(GutterIconRenderer.Alignment.LEFT)
              .setTarget(JavaClassUtils.findClass(psiField.getProject(), psiField.getType().getCanonicalText()))
              .createLineMarkerInfo(psiField.getNameIdentifier()));
    }
  }

  public static boolean isSpringProject(@NotNull Module module) {
    if (SpringFacet.exists(module)) {
      return true;
    }
    SpringManager manager = SpringManager.getInstance(module.getProject());
    return !manager.getAllModels(module).isEmpty();
  }

  private boolean isTargetField(@NotNull PsiField field) {
    if (field.getType() instanceof PsiClassReferenceType) {
      for (String fqn : INJECTION_ANNOTATIONS) {
        if (field.getAnnotation(fqn) != null) {
          return true;
        }
      }
    }
    return false;
  }
}
