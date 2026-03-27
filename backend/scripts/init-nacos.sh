#!/bin/bash
# 等待 Nacos 启动
echo "Waiting for Nacos to be ready..."
until curl -s http://nacos:8848/nacos/ > /dev/null 2>&1; do
  sleep 2
done
echo "Nacos is ready. Creating namespace..."

# 创建 material_dev 命名空间
curl -s -X POST "http://nacos:8848/nacos/v1/console/namespaces" \
  -d "customNamespaceId=material_dev&namespaceName=material_dev&namespaceDesc=教辅资料系统开发环境"

echo ""
echo "Namespace material_dev created successfully."
