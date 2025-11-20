package org.qk.plugin.sqlmapper.inspection;

import com.intellij.codeInspection.*;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTypesUtil;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.qk.plugin.sqlmapper.util.JavaClassUtils;
import org.qk.plugin.sqlmapper.util.MapperUtils;

/**
 * MapperInspection
 *
 * @author Kun Qian
 * @date 2025/11/5 19:12
 */
public class MapperInspection extends AbstractBaseJavaLocalInspectionTool {
  @Override
  public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
    return new JavaElementVisitor() {
      @Override
      public void visitClass(@NotNull PsiClass aClass) {
        if (JavaClassUtils.isMapperClass(aClass) && isMapperXMLMissing(aClass)) {
          holder.registerProblem(
              Objects.requireNonNull(aClass.getNameIdentifier()),
              "No Mapper XML found for class '#ref'",
              ProblemHighlightType.GENERIC_ERROR);
        }
      }

      @Override
      public void visitField(@NotNull PsiField field) {
        PsiClass psiClass = PsiTypesUtil.getPsiClass(field.getType());
        if (JavaClassUtils.isMapperClass(psiClass) && isMapperXMLMissing(Objects.requireNonNull(psiClass))) {
          holder.registerProblem(
              field.getNameIdentifier(),
              "Referenced Mapper class '#ref' has no XML definition",
              ProblemHighlightType.GENERIC_ERROR);
        }
      }

      @Override
      public void visitMethod(@NotNull PsiMethod method) {
        if (JavaClassUtils.isMapperClass(method) && isMappedStatementMissing(method)) {
          holder.registerProblem(
              Objects.requireNonNull(method.getNameIdentifier()),
              "No XML statement found for method '#ref'",
              ProblemHighlightType.GENERIC_ERROR);
        }
      }

      @Override
      public void visitReferenceExpression(@NotNull PsiReferenceExpression expression) {
        PsiElement resolved = expression.resolve();
        if (resolved instanceof PsiMethod method && JavaClassUtils.isMapperClass(method) && isMappedStatementMissing(method)) {
          holder.registerProblem(
              expression,
              "Referenced method '#ref' has no XML statement",
              ProblemHighlightType.GENERIC_ERROR);
        }
      }
    };
  }

  private boolean isMapperXMLMissing(@NotNull PsiClass psiClass) {
    String qualifiedName = psiClass.getQualifiedName();
    if (StringUtils.isBlank(qualifiedName)) {
      return false;
    }
    return MapperUtils.findDomElements(psiClass.getProject(), qualifiedName).isEmpty();
  }

  private boolean isMappedStatementMissing(@NotNull PsiMethod method) {
    var domElements = MapperUtils.findDomElements(method.getProject(), JavaClassUtils.getQualifiedName(method));
    return domElements.stream()
        .flatMap(dom -> dom.getRootElement().getStatements().stream())
        .noneMatch(stmt -> method.getName().equals(stmt.getId().getStringValue()));
  }
}
