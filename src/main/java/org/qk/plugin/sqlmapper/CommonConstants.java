package org.qk.plugin.sqlmapper;

import java.util.Set;

/**
 * CommonConstants
 *
 * @author Kun Qian
 * @date 2025/10/17 18:40
 */
public final class CommonConstants {
  public static final String PLUGIN_ID = "sql-mapper";
  public static final String PLUGIN_NAME = "SQL Mapper";

  // root
  public static final String MAPPER_ROOT_TAG = "mapper";
  public static final String MAPPER_ROOT_ATTRIBUTE = "namespace";
  // node
  public static final Set<String> MAPPER_NODE_TAGS = Set.of("select", "insert", "update", "delete");
  public static final String MAPPER_NODE_SELECT = "select";
  public static final String MAPPER_NODE_INSERT = "insert";
  public static final String MAPPER_NODE_UPDATE = "update";
  public static final String MAPPER_NODE_DELETE = "delete";
  public static final String MAPPER_NODE_ATTRIBUTE = "id";
}
