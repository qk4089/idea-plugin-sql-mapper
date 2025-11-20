package org.qk.plugin.sqlmapper.provider;

import static org.qk.plugin.sqlmapper.CommonConstants.*;

import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerProvider;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiWhiteSpace;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.psi.xml.XmlToken;
import com.intellij.util.xml.DomFileElement;
import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.qk.plugin.sqlmapper.dom.Mapper;
import org.qk.plugin.sqlmapper.provider.extensions.SafeNavigationGutterIconBuilder;
import org.qk.plugin.sqlmapper.util.JavaClassUtils;
import org.qk.plugin.sqlmapper.util.MapperUtils;

/**
 * StatementLineMarkerProvider
 *
 * @author Kun Qian
 * @date 2025/10/23 18:33
 */
public class StatementLineMarkerProvider extends RelatedItemLineMarkerProvider {
  @Override
  public void collectNavigationMarkers(@NotNull PsiElement element, @NotNull Collection<? super RelatedItemLineMarkerInfo<?>> result) {
    if (!(element instanceof XmlToken token) || !isValidToken(token)) {
      return;
    }
    DomFileElement<Mapper> domElement = MapperUtils.findDomElement((XmlFile) token.getContainingFile());
    if (domElement == null) {
      return;
    }
    String qualifiedName = MapperUtils.getNamespace(domElement.getRootElement());
    PsiClass psiClass = JavaClassUtils.findClass(token.getProject(), qualifiedName);
    if (JavaClassUtils.isMapperClass(psiClass)) {
      PsiElement target = getTarget(token, psiClass);
      if (target != null) {
        result.add(
            SafeNavigationGutterIconBuilder.create(AllIcons.Gutter.ImplementingMethod)
                .setAlignment(GutterIconRenderer.Alignment.LEFT)
                .setTarget(target)
                .createLineMarkerInfo(token));
      }
    }
  }

  private boolean isValidToken(XmlToken token) {
    return isRootTag(token) || isNodeTag(token);
  }

  private boolean isRootTag(@NotNull XmlToken token) {
    return MAPPER_ROOT_TAG.equals(token.getText())
        && token.getPrevSibling().getText().equals("<")
        && token.getNextSibling() instanceof PsiWhiteSpace;
  }

  private boolean isNodeTag(@NotNull XmlToken token) {
    return MAPPER_NODE_TAGS.contains(token.getText())
        && token.getPrevSibling().getText().equals("<")
        && token.getNextSibling() instanceof PsiWhiteSpace;
  }

  @Nullable
  private PsiElement getTarget(@NotNull XmlToken token, @Nullable PsiClass psiClass) {
    if (Objects.nonNull(psiClass) && isNodeTag(token)) {
      XmlTag xmlTag = Objects.requireNonNull(PsiTreeUtil.getParentOfType(token, XmlTag.class));
      String methodName = xmlTag.getAttributeValue(MAPPER_NODE_ATTRIBUTE);
      if (StringUtils.isNotBlank(methodName)) {
        return Arrays.stream(psiClass.getMethods())
            .filter(method -> method.getName().equals(methodName))
            .findFirst()
            .orElse(null);
      }
    }
    return psiClass;
  }
}
