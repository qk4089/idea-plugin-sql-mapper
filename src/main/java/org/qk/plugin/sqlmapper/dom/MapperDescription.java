package org.qk.plugin.sqlmapper.dom;

import static org.qk.plugin.sqlmapper.CommonConstants.MAPPER_ROOT_TAG;

import com.intellij.util.xml.DomFileDescription;

/**
 * MapperDescription
 *
 * @author Kun Qian
 * @date 2025/10/11 18:44
 */
public class MapperDescription extends DomFileDescription<Mapper> {
  public MapperDescription() {
    super(Mapper.class, MAPPER_ROOT_TAG);
  }
}
