package org.qk.plugin.sqlmapper.provider;

import static org.qk.plugin.sqlmapper.CommonConstants.MAPPER_NODE_ATTRIBUTE;

import com.intellij.codeInsight.daemon.*;
import com.intellij.psi.*;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.xml.DomElement;
import com.intellij.util.xml.DomFileElement;
import java.util.Collection;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.qk.plugin.sqlmapper.util.JavaClassUtils;
import org.qk.plugin.sqlmapper.util.MapperUtils;

/**
 * MapperLineMarkerProvider
 *
 * @author Kun Qian
 * @date 2025/9/25 18:27
 */
public class MapperLineMarkerProvider extends RelatedItemLineMarkerProvider {
  @Override
  public void collectNavigationMarkers(@NotNull PsiElement element, @NotNull Collection<? super RelatedItemLineMarkerInfo<?>> result) {
    if (element instanceof PsiNameIdentifierOwner nameIdentifierOwner) {
      PsiElement nameIdentifier = nameIdentifierOwner.getNameIdentifier();
      if (Objects.isNull(nameIdentifier) || !JavaClassUtils.isMapperClass(element)) {
        return;
      }
      AbstractMarkerCollector<PsiElement> collector = generateCollector(element);
      collector.collect(element, result);
    }
  }

  @NotNull
  @SuppressWarnings("unchecked")
  private <T extends PsiElement> AbstractMarkerCollector<T> generateCollector(@NotNull PsiElement element) {
    if (element instanceof PsiClass) {
      return (AbstractMarkerCollector<T>) PsiClassMarkerCollector.getInstance();
    }
    if (element instanceof PsiMethod) {
      return (AbstractMarkerCollector<T>) PsiMethodMarkerCollector.getInstance();
    }
    return (AbstractMarkerCollector<T>) AbstractMarkerCollector.NopMarkerCollector.getInstance();
  }

  private static class PsiClassMarkerCollector extends AbstractMarkerCollector<PsiClass> {
    private static final PsiClassMarkerCollector INSTANCE = new PsiClassMarkerCollector();

    public static PsiClassMarkerCollector getInstance() {
      return INSTANCE;
    }

    @Override
    public Collection<? extends PsiElement> getTargets(@NotNull PsiClass psiClass) {
      String qualifiedName = Objects.requireNonNull(psiClass.getQualifiedName());
      var domElements = MapperUtils.findDomElements(psiClass.getProject(), qualifiedName);
      return domElements.stream().map(DomFileElement::getRootTag).toList();
    }
  }

  private static class PsiMethodMarkerCollector extends AbstractMarkerCollector<PsiMethod> {
    private static final PsiMethodMarkerCollector INSTANCE = new PsiMethodMarkerCollector();

    public static PsiMethodMarkerCollector getInstance() {
      return INSTANCE;
    }

    @Override
    public Collection<? extends PsiElement> getTargets(@NotNull PsiMethod psiMethod) {
      String qualifiedName = JavaClassUtils.getQualifiedName(psiMethod);
      var domElements = MapperUtils.findDomElements(psiMethod.getProject(), qualifiedName);
      return domElements.stream()
          .flatMap(
              domElement -> {
                String methodName = psiMethod.getName();
                return domElement.getRootElement().getStatements().stream()
                    .filter(idDomElement -> methodName.equals(idDomElement.getId().getStringValue()))
                    .map(DomElement::getXmlTag);
              })
          .toList();
    }

    @NotNull
    @Override
    public String getPresentationName(@NotNull PsiElement element) {
      String name = element.getContainingFile().getName();
      if (element instanceof XmlTag xmlTag) {
        name += " -> " + xmlTag.getName() + "::" + xmlTag.getAttributeValue(MAPPER_NODE_ATTRIBUTE);
      }
      return name;
    }
  }
}
