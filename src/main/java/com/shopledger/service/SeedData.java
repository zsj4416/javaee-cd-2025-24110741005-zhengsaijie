package com.shopledger.service;

import com.shopledger.dao.CategoryDao;
import com.shopledger.dao.ProductDao;
import com.shopledger.dao.ReminderDao;
import com.shopledger.dao.SettingDao;
import com.shopledger.dao.StockMovementDao;
import com.shopledger.dao.TransactionDao;
import com.shopledger.dao.UserDao;
import com.shopledger.model.Category;
import com.shopledger.model.Product;
import com.shopledger.model.Reminder;
import com.shopledger.model.StockMovement;
import com.shopledger.model.Transaction;
import com.shopledger.model.User;
import com.shopledger.util.Db;
import com.shopledger.util.PasswordUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 首次启动时写入演示数据，便于直接体验收支、库存、报表和提醒。
 */
public class SeedData {

    private static final Random RANDOM = new Random(20261223L);
    private static final int HISTORY_DAYS = 90;
    private static final String[] PAYMENTS = {"微信", "支付宝", "现金", "银行卡"};
    private static final String[] DAILY_EXPENSE_REMARKS = {
            "购物袋补充", "小票纸采购", "店面清洁用品", "货架标签耗材",
            "照明灯泡更换", "冰柜除霜用品", "收银台文具", "防潮用品"
    };

    private final UserDao userDao = new UserDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final ProductDao productDao = new ProductDao();
    private final TransactionDao transactionDao = new TransactionDao();
    private final StockMovementDao movementDao = new StockMovementDao();
    private final ReminderDao reminderDao = new ReminderDao();
    private final SettingDao settingDao = new SettingDao();

    public void seedIfEmpty() {
        if (userDao.count() > 0) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(PasswordUtil.hash("admin123"));
        admin.setDisplayName("店主");
        admin.setRole("ADMIN");
        long adminId = userDao.insert(admin);

        seedCategories();
        List<Product> products = seedProducts();
        seedBusinessData(adminId, products);
        seedReminders();
        settingDao.put("demo.lastGeneratedDate", LocalDate.now().toString());
    }

    private void seedCategories() {
        String[][] income = {
                {"销售收入", "10"}, {"服务收入", "20"}, {"其他收入", "30"}
        };
        String[][] expense = {
                {"进货", "10"}, {"房租", "20"}, {"水电", "30"}, {"工资", "40"}, {"运费", "50"}, {"其他支出", "60"}
        };
        for (String[] row : income) {
            createCategory(row[0], "INCOME", Integer.parseInt(row[1]));
        }
        for (String[] row : expense) {
            createCategory(row[0], "EXPENSE", Integer.parseInt(row[1]));
        }
    }

    private void createCategory(String name, String type, int sortOrder) {
        Category category = new Category();
        category.setName(name);
        category.setType(type);
        category.setSortOrder(sortOrder);
        categoryDao.insert(category);
    }

    private List<Product> seedProducts() {
        Object[][] data = {
                {"YZ101", "东方树叶 茉莉花茶 500ml", "饮品", "瓶", "3.00", "5.00", 38, 12},
                {"YZ102", "元气森林 白桃气泡水 480ml", "饮品", "瓶", "3.20", "5.50", 26, 10},
                {"YZ103", "康师傅 冰红茶 500ml", "饮品", "瓶", "2.10", "3.50", 19, 10},
                {"NZ201", "蒙牛 纯牛奶 200ml", "乳制品", "盒", "2.40", "3.80", 44, 12},
                {"NZ202", "光明 原味酸奶 100g", "乳制品", "杯", "2.80", "4.50", 9, 8},
                {"LS301", "乐事 黄瓜味薯片 70g", "休闲零食", "袋", "4.00", "6.00", 24, 8},
                {"LS302", "奥利奥 夹心饼干 97g", "休闲零食", "盒", "4.80", "7.50", 16, 6},
                {"LS303", "三只松鼠 每日坚果 25g", "休闲零食", "袋", "3.50", "5.50", 31, 10},
                {"LS304", "双汇 王中王火腿肠 30g", "休闲零食", "根", "0.90", "1.50", 75, 20},
                {"LS305", "老街口 焦糖瓜子 108g", "休闲零食", "袋", "3.20", "5.00", 14, 6},
                {"HB401", "桃李 豆沙面包 80g", "烘焙", "袋", "2.20", "3.50", 7, 6},
                {"HB402", "达利园 软面包 200g", "烘焙", "袋", "4.60", "7.00", 13, 6},
                {"RY501", "清风 抽纸 3层", "日用品", "包", "2.70", "4.20", 35, 10},
                {"RY502", "立白 洗洁精 500g", "日用品", "瓶", "5.20", "8.50", 11, 5},
                {"TY601", "海天 金标生抽 500ml", "调味品", "瓶", "6.80", "10.00", 17, 6},
                {"LD701", "思念 猪肉白菜水饺 400g", "冷冻食品", "袋", "8.50", "13.00", 8, 6}
        };
        List<Product> products = new ArrayList<>();
        for (Object[] row : data) {
            Product product = new Product();
            product.setSku((String) row[0]);
            product.setName((String) row[1]);
            product.setCategory((String) row[2]);
            product.setUnit((String) row[3]);
            product.setCostPrice(new BigDecimal((String) row[4]));
            product.setSalePrice(new BigDecimal((String) row[5]));
            product.setStock((Integer) row[6]);
            product.setAlertThreshold((Integer) row[7]);
            product.setStatus(1);
            long id = productDao.insert(product);
            product.setId(id);
            products.add(product);
        }
        return products;
    }

    private void seedBusinessData(long adminId, List<Product> products) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(HISTORY_DAYS - 1);

        // 先随机生成销售明细，再按“期初入库 + 销售出库 = 当前库存”补入库记录
        List<Sale> sales = new ArrayList<>();
        int[] soldTotals = new int[products.size()];
        for (LocalDate day = start; !day.isAfter(today); day = day.plusDays(1)) {
            int base = day.getDayOfWeek().getValue() >= 6 ? 12 : 8;
            int count = base + RANDOM.nextInt(4);
            for (int i = 0; i < count; i++) {
                int index = RANDOM.nextInt(products.size());
                Product product = products.get(index);
                int quantity = 1 + RANDOM.nextInt(3);
                Sale sale = new Sale();
                sale.day = day;
                sale.product = product;
                sale.quantity = quantity;
                sale.unitPrice = product.getSalePrice();
                sales.add(sale);
                soldTotals[index] += quantity;
            }
        }

        Category salesCategory = categoryByName("销售收入", "INCOME");
        Category serviceCategory = categoryByName("服务收入", "INCOME");
        Category otherIncomeCategory = categoryByName("其他收入", "INCOME");
        Category purchaseCategory = categoryByName("进货", "EXPENSE");
        Category rentCategory = categoryByName("房租", "EXPENSE");
        Category utilityCategory = categoryByName("水电", "EXPENSE");
        Category salaryCategory = categoryByName("工资", "EXPENSE");
        Category shippingCategory = categoryByName("运费", "EXPENSE");
        Category otherExpenseCategory = categoryByName("其他支出", "EXPENSE");

        Db.inTransaction(conn -> {
            for (int i = 0; i < products.size(); i++) {
                Product product = products.get(i);
                StockMovement initial = new StockMovement();
                initial.setProductId(product.getId());
                initial.setType("IN");
                initial.setQuantity(product.getStock() + soldTotals[i]);
                initial.setUnitPrice(product.getCostPrice());
                initial.setNote("期初入库");
                initial.setOccurredAt(start.minusDays(15));
                initial.setOperatorId(adminId);
                movementDao.insert(conn, initial);
            }

            for (Sale sale : sales) {
                BigDecimal amount = sale.unitPrice.multiply(BigDecimal.valueOf(sale.quantity))
                        .setScale(2, RoundingMode.HALF_UP);
                Transaction txn = new Transaction();
                txn.setType("INCOME");
                txn.setCategoryId(salesCategory.getId());
                txn.setAmount(amount);
                txn.setTxnDate(sale.day);
                txn.setPaymentMethod(PAYMENTS[RANDOM.nextInt(PAYMENTS.length)]);
                txn.setRemark("零售：" + sale.product.getName() + " × " + sale.quantity);
                txn.setCreatedBy(adminId);
                long txnId = transactionDao.insert(conn, txn);

                StockMovement movement = new StockMovement();
                movement.setProductId(sale.product.getId());
                movement.setType("OUT");
                movement.setQuantity(sale.quantity);
                movement.setUnitPrice(sale.unitPrice);
                movement.setNote("前台零售");
                movement.setOccurredAt(sale.day);
                movement.setOperatorId(adminId);
                movement.setTransactionId(txnId);
                movementDao.insert(conn, movement);
            }

            for (LocalDate day = start; !day.isAfter(today); day = day.plusDays(1)) {
                int dayOfMonth = day.getDayOfMonth();
                if (dayOfMonth == 1) {
                    insertExpense(conn, adminId, rentCategory, new BigDecimal("1800.00"), day, "门店房租");
                    insertExpense(conn, adminId, salaryCategory, new BigDecimal("1100.00"), day, "兼职员工工资");
                }
                if (dayOfMonth == 6) {
                    insertExpense(conn, adminId, utilityCategory,
                            BigDecimal.valueOf(150 + RANDOM.nextInt(160)), day, "水电费");
                }
                if (day.getDayOfWeek().getValue() == 3) {
                    insertExpense(conn, adminId, purchaseCategory,
                            BigDecimal.valueOf(320 + RANDOM.nextInt(380)), day, "周补货");
                    insertExpense(conn, adminId, shippingCategory,
                            BigDecimal.valueOf(12 + RANDOM.nextInt(22)), day, "进货运费");
                }
                // 每天至少一笔小额支出，避免出现只有收入、没有支出的日期
                String dailyRemark = DAILY_EXPENSE_REMARKS[RANDOM.nextInt(DAILY_EXPENSE_REMARKS.length)];
                insertExpense(conn, adminId, otherExpenseCategory,
                        BigDecimal.valueOf(6 + RANDOM.nextInt(38)), day, dailyRemark);
                if (RANDOM.nextInt(100) < 10) {
                    insertIncome(conn, adminId, serviceCategory,
                            BigDecimal.valueOf(30 + RANDOM.nextInt(120)), day, "代收快递服务费");
                }
                if (RANDOM.nextInt(100) < 3) {
                    insertIncome(conn, adminId, otherIncomeCategory,
                            BigDecimal.valueOf(20 + RANDOM.nextInt(80)), day, "废品回收");
                }
            }
            return null;
        });
    }

    private void insertExpense(Connection conn, long adminId, Category category, BigDecimal amount,
                               LocalDate day, String remark) throws java.sql.SQLException {
        Transaction txn = new Transaction();
        txn.setType("EXPENSE");
        txn.setCategoryId(category.getId());
        txn.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        txn.setTxnDate(day);
        txn.setPaymentMethod(PAYMENTS[RANDOM.nextInt(PAYMENTS.length)]);
        txn.setRemark(remark);
        txn.setCreatedBy(adminId);
        transactionDao.insert(conn, txn);
    }

    private void insertIncome(Connection conn, long adminId, Category category, BigDecimal amount,
                              LocalDate day, String remark) throws java.sql.SQLException {
        Transaction txn = new Transaction();
        txn.setType("INCOME");
        txn.setCategoryId(category.getId());
        txn.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        txn.setTxnDate(day);
        txn.setPaymentMethod(PAYMENTS[RANDOM.nextInt(PAYMENTS.length)]);
        txn.setRemark(remark);
        txn.setCreatedBy(adminId);
        transactionDao.insert(conn, txn);
    }

    private void seedReminders() {
        Object[][] data = {
                {"月底盘点冰柜", "核对冷冻食品与酸奶的保质期，提前下架临期商品。", 3, "HIGH"},
                {"补货：酸奶/豆沙面包", "这两类商品库存偏低，联系供应商本周补货。", 0, "HIGH"},
                {"核对上周收款", "核对微信、支付宝、现金和挂账，确认无遗漏。", 2, "MEDIUM"},
                {"续缴店铺宽带费", "宽带套餐每月自动续费，检查扣款是否成功。", 9, "MEDIUM"},
                {"更换收银台小票纸", "备用小票纸只剩两卷，下班前补充。", 15, "LOW"}
        };
        for (Object[] row : data) {
            Reminder reminder = new Reminder();
            reminder.setTitle((String) row[0]);
            reminder.setContent((String) row[1]);
            reminder.setDueDate(LocalDate.now().plusDays((Integer) row[2]));
            reminder.setPriority((String) row[3]);
            reminder.setDone(false);
            reminderDao.insert(reminder);
        }
    }

    private Category categoryByName(String name, String type) {
        for (Category category : categoryDao.findByType(type)) {
            if (name.equals(category.getName())) {
                return category;
            }
        }
        throw new IllegalStateException("缺少演示分类：" + name);
    }

    private static class Sale {
        private LocalDate day;
        private Product product;
        private int quantity;
        private BigDecimal unitPrice;
    }
}
