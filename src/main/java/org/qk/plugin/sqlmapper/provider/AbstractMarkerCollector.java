package org.qk.plugin.sqlmapper.provider;

import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo;
import com.intellij.codeInsight.navigation.impl.PsiTargetPresentationRenderer;
import com.intellij.icons.AllIcons;
import com.intellij.icons.AllIcons.FileTypes;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.openapi.project.ProjectUtil;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.platform.backend.presentation.TargetPresentation;
import com.intellij.psi.*;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.qk.plugin.sqlmapper.provider.extensions.SafeNavigationGutterIconBuilder;

/**
 * Used for Mapper Interface
 *
 * @author Kun Qian
 * @date 2025/11/6 19:32
 */
@SuppressWarnings("all")
public abstract class AbstractMarkerCollector<T extends PsiElement> {

  public void collect(@NotNull T element, @NotNull Collection<? super RelatedItemLineMarkerInfo<?>> result) {
    PsiElement nameIdentifier = Objects.requireNonNull(((PsiNameIdentifierOwner) element).getNameIdentifier());
    result.add(
        SafeNavigationGutterIconBuilder.create(AllIcons.Gutter.ImplementedMethod)
            .setAlignment(GutterIconRenderer.Alignment.RIGHT)
            .setPopupTitle("Choose Implementations")
            .setTargets(ReadAction.compute(() -> getTargets(element)))
            .setTargetRenderer(
                () ->
                    new PsiTargetPresentationRenderer<>() {
                      @NotNull
                      @Override
                      public TargetPresentation getPresentation(@NotNull PsiElement element) {
                        return processTargetPresentation(element);
                      }
                    })
            .createLineMarkerInfo(nameIdentifier));
  }

  protected abstract Collection<? extends PsiElement> getTargets(@NotNull T element);

  @NotNull
  protected String getPresentationName(@NotNull PsiElement element) {
    return element.getContainingFile().getName();
  }

  private TargetPresentation processTargetPresentation(@NotNull PsiElement element) {
    String name = getPresentationName(element);
    PsiFile psiFile = element.getContainingFile();
    String filePath =
        VfsUtilCore.getRelativePath(
            psiFile.getVirtualFile(), ProjectUtil.guessProjectDir(element.getProject()));

    return TargetPresentation.builder(name)
        .icon(FileTypes.Xml)
        .containerText(filePath)
        .presentation();
  }

  public static class NopMarkerCollector extends AbstractMarkerCollector<PsiElement> {
    private static final NopMarkerCollector INSTANCE = new NopMarkerCollector();

    public static NopMarkerCollector getInstance() {
      return INSTANCE;
    }

    @Override
    public Collection<? extends PsiElement> getTargets(@NotNull PsiElement element) {
      return List.of();
    }
  }
}
