package org.qk.plugin.sqlmapper.util;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.psi.JavaPsiFacade;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiPackage;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.util.ObjectUtils;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.qk.plugin.sqlmapper.ui.MapperConfig;

/**
 * JavaClassUtils
 *
 * @author Kun Qian
 * @date 2025/11/4 20:55
 */
public final class JavaClassUtils {
  @NotNull
  public static List<PsiClass> findAllClasses(@NotNull Module module) {
    List<String> prefixes = MapperConfig.getInstance(module.getProject()).getPathPrefix();
    if (prefixes.isEmpty()) {
      return List.of();
    }

    GlobalSearchScope scope = GlobalSearchScope.moduleWithDependenciesAndLibrariesScope(module, false);
    return prefixes.stream()
        .map(prefix -> JavaPsiFacade.getInstance(module.getProject()).findPackage(prefix))
        .flatMap(pkg -> getClasses(pkg, scope).stream().filter(JavaClassUtils::isMapperClass))
        .toList();
  }

  private static List<PsiClass> getClasses(@Nullable PsiPackage psiPackage, @NotNull GlobalSearchScope scope) {
    if (Objects.isNull(psiPackage)) {
      return List.of();
    }

    List<PsiClass> classes = Arrays.stream(psiPackage.getClasses(scope)).collect(Collectors.toList());
    for (PsiPackage subPackage : psiPackage.getSubPackages()) {
      classes.addAll(getClasses(subPackage, scope));
    }
    return classes;
  }

  @Nullable
  public static PsiClass findClass(@NotNull Project project, @NotNull String qualifiedName) {
    return JavaPsiFacade.getInstance(project).findClass(qualifiedName, GlobalSearchScope.allScope(project));
  }

  @NotNull
  public static String getQualifiedName(@NotNull PsiMethod method) {
    PsiClass psiClass = method.getContainingClass();
    if (psiClass == null) {
      return "";
    }
    return ObjectUtils.notNull(psiClass.getQualifiedName(), "");
  }

  @Nullable
  public static PsiClass getPsiClass(@Nullable PsiElement element) {
    if (element == null) return null;
    if (element instanceof PsiClass cls) {
      return cls;
    }
    if (element instanceof PsiMethod method) {
      return method.getContainingClass();
    }
    return null;
  }

  public static boolean isMapperClass(@Nullable PsiElement element) {
    PsiClass psiClass = getPsiClass(element);
    if (psiClass == null || !psiClass.isInterface()) {
      return false;
    }

    String qualifiedName = psiClass.getQualifiedName();
    if (StringUtils.isBlank(qualifiedName)) {
      return false;
    }

    return MapperConfig.getInstance(element.getProject()).getPathPrefix().stream().anyMatch(qualifiedName::startsWith);
  }
}
