package com.hmall.item.es;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmall.item.domain.po.Item;
import com.hmall.item.domain.po.ItemDoc;
import com.hmall.item.service.IItemService;
import org.apache.http.HttpHost;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

@SpringBootTest(properties = "spring.profiles.active=local")
public class ElasticDocumentTest {
    private RestHighLevelClient client;
    @Autowired
    private IItemService itemService;
    /*
    测试开始
     */
    @BeforeEach
    void setUp() {
        client = new RestHighLevelClient(RestClient
                .builder(HttpHost.create("http://192.168.150.200:9200")));
    }
    @Test
    void testConnect() {
        System.out.println(client);
    }
    /**
     * 测试结束关闭连接
     */
    @AfterEach
    void tearDown() throws IOException {
        if(client != null){
            client.close();
        }
    }
    @Test
    void testAddDocument() throws IOException {
        // 0.准备文档数据
        // 查询数据库数据
        Item item = itemService.getById(2339859L);
        // 把数据库数据转化为文档数据
        ItemDoc itemDoc = BeanUtil.copyProperties(item, ItemDoc.class);
        // 1.准备Request
        IndexRequest items = new IndexRequest("items").id(itemDoc.getId());
        // 2.准备请求参数
        items.source(JSONUtil.toJsonStr(itemDoc), XContentType.JSON);
        // 3.发送请求
        client.index(items, RequestOptions.DEFAULT);
    }
    @Test
    void testDeleteDocuments() throws IOException {
        // 1.创建删除request对象
        DeleteRequest items = new DeleteRequest("items", "2339859");
        // 2.删除文档
        client.delete(items, RequestOptions.DEFAULT);
    }
    @Test
    void testGetDocument() throws IOException {
        // 1.创建查询request对象
        GetRequest queryItems = new GetRequest("items", "2339859");
        // 2.查询文档
        GetResponse response = client.get(queryItems, RequestOptions.DEFAULT);
        String json = response.getSourceAsString();
        // 对JSON数据进行反序列化
        ItemDoc itemDoc = JSONUtil.toBean(json, ItemDoc.class);
        System.out.println("itemDoc:"+itemDoc);
    }
    @Test
    void testUpdateDocument() throws IOException {
        // 1.创建更新request对象
        UpdateRequest updateItems = new UpdateRequest("items", "2339859");
        updateItems.doc(
                "price", 9999,
                "commentCount", 10
        );
        client.update(updateItems, RequestOptions.DEFAULT);
    }
    @Test
    void testBulk() throws IOException {
        int pageNo = 1;
        int pageSize = 500;
        while (true) {
            // 0.准备文档数据
            Page<Item> page = itemService.lambdaQuery()
                    .eq(Item::getStatus, 1)
                    .page(new Page<>(pageNo, pageSize));
            List<Item> records = page.getRecords();
            if(records == null || records.isEmpty()){
                return;
            }
            List<ItemDoc> itemDocs = BeanUtil.copyToList(records, ItemDoc.class);
            // 1.创建Request
            BulkRequest request = new BulkRequest();
            // 2.准备请求参数
            itemDocs.forEach(
                     itemDoc -> {
                        request.add(new IndexRequest("items").id(itemDoc.getId()).source(JSONUtil.toJsonStr(itemDoc), XContentType.JSON));
                    }
            );
            // 3.发送请求
            client.bulk(request, RequestOptions.DEFAULT);
            // 4.翻页处理
            pageNo++;
        }
    }
}
