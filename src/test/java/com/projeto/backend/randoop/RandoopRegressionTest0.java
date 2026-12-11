package com.projeto.backend.randoop;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class RandoopRegressionTest0 {

    public static boolean debug = false;

    public void assertBooleanArrayEquals(boolean[] expectedArray, boolean[] actualArray) {
        if (expectedArray.length != actualArray.length) {
            throw new AssertionError("Array lengths differ: " + expectedArray.length + " != " + actualArray.length);
        }
        for (int i = 0; i < expectedArray.length; i++) {
            if (expectedArray[i] != actualArray[i]) {
                throw new AssertionError("Arrays differ at index " + i + ": " + expectedArray[i] + " != " + actualArray[i]);
            }
        }
    }

    @Test
    public void test01() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test01");
        com.projeto.backend.model.Context context1 = null;
        com.projeto.backend.dto.CategoryRequest categoryRequest2 = new com.projeto.backend.dto.CategoryRequest("hi!", context1);
    }

    @Test
    public void test02() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test02");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler0 = new com.projeto.backend.exception.ApiExceptionHandler();
        jakarta.persistence.EntityNotFoundException entityNotFoundException1 = null;
        // The following exception was thrown during execution in test generation
        try {
            org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity2 = apiExceptionHandler0.handleEntityNotFound(entityNotFoundException1);
            org.junit.Assert.fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"jakarta.persistence.EntityNotFoundException.getMessage()\" because \"exception\" is null");
        } catch (java.lang.NullPointerException e) {
            // Expected exception.
        }
    }

    @Test
    public void test03() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test03");
        java.time.LocalDate localDate0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.Context context2 = null;
        com.projeto.backend.model.TransactionType transactionType3 = null;
        java.util.UUID uUID5 = null;
        com.projeto.backend.dto.DashboardQuery dashboardQuery6 = new com.projeto.backend.dto.DashboardQuery(localDate0, localDate1, context2, transactionType3, "hi!", uUID5);
        java.lang.Class<?> wildcardClass7 = dashboardQuery6.getClass();
        org.junit.Assert.assertNotNull(wildcardClass7);
    }

    @Test
    public void test04() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test04");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler0 = new com.projeto.backend.exception.ApiExceptionHandler();
        com.projeto.backend.exception.DuplicateCnpjException duplicateCnpjException1 = null;
        // The following exception was thrown during execution in test generation
        try {
            org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity2 = apiExceptionHandler0.handleDuplicateCnpj(duplicateCnpjException1);
            org.junit.Assert.fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"com.projeto.backend.exception.DuplicateCnpjException.getMessage()\" because \"exception\" is null");
        } catch (java.lang.NullPointerException e) {
            // Expected exception.
        }
    }

    @Test
    public void test05() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test05");
        com.projeto.backend.dto.DashboardResponse.Period period0 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances1 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary2 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals3 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray4 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList5 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean6 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList5, categoryTotalArray4);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray7 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList8 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean9 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList8, monthlyFlowArray7);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray10 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList11 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean12 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList11, recentTransactionArray10);
        com.projeto.backend.dto.DashboardResponse dashboardResponse13 = new com.projeto.backend.dto.DashboardResponse(period0, balances1, summary2, withdrawals3, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList5, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList8, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList11);
        java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList14 = dashboardResponse13.cashFlow();
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals15 = dashboardResponse13.withdrawals();
        org.junit.Assert.assertNotNull(categoryTotalArray4);
        org.junit.Assert.assertArrayEquals(categoryTotalArray4, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + false + "'", boolean6 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray7);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray7, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean9 + "' != '" + false + "'", boolean9 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray10);
        org.junit.Assert.assertArrayEquals(recentTransactionArray10, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean12 + "' != '" + false + "'", boolean12 == false);
        org.junit.Assert.assertNotNull(monthlyFlowList14);
        org.junit.Assert.assertNull(withdrawals15);
    }

    @Test
    public void test06() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test06");
        com.projeto.backend.model.BusinessType businessType2 = null;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Company company6 = new com.projeto.backend.model.Company("", "", businessType2, "hi!", true, user5);
        com.projeto.backend.model.User user7 = company6.getUser();
        java.lang.String str8 = company6.getName();
        org.junit.Assert.assertNull(user7);
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "" + "'", str8, "");
    }

    @Test
    public void test07() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test07");
        com.projeto.backend.dto.DatabaseHealthResponse databaseHealthResponse3 = new com.projeto.backend.dto.DatabaseHealthResponse("hi!", "hi!", (long) (-1));
        boolean boolean5 = databaseHealthResponse3.equals((java.lang.Object) (short) 10);
        org.junit.Assert.assertTrue("'" + boolean5 + "' != '" + false + "'", boolean5 == false);
    }

    @Test
    public void test08() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test08");
        com.projeto.backend.dto.LoginRequest loginRequest2 = new com.projeto.backend.dto.LoginRequest("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "");
    }

    @Test
    public void test09() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test09");
        com.projeto.backend.model.Device device1 = null;
        // The following exception was thrown during execution in test generation
        try {
            com.projeto.backend.model.AccessToken accessToken2 = new com.projeto.backend.model.AccessToken("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", device1);
            org.junit.Assert.fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"com.projeto.backend.model.Device.getUser()\" because \"device\" is null");
        } catch (java.lang.NullPointerException e) {
            // Expected exception.
        }
    }

    @Test
    public void test10() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test10");
        com.projeto.backend.model.Income income0 = new com.projeto.backend.model.Income();
        java.util.UUID uUID1 = income0.getId();
        org.junit.Assert.assertNull(uUID1);
    }

    @Test
    public void test11() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test11");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal3 = null;
        java.math.BigDecimal bigDecimal4 = null;
        java.time.Instant instant5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.BankAccountResponse bankAccountResponse8 = new com.projeto.backend.dto.BankAccountResponse(uUID0, "", "", bigDecimal3, bigDecimal4, instant5, context6, uUID7);
        java.math.BigDecimal bigDecimal9 = bankAccountResponse8.initialBalance();
        java.lang.String str10 = bankAccountResponse8.toString();
        java.lang.String str11 = bankAccountResponse8.financialInstitution();
        org.junit.Assert.assertNull(bigDecimal9);
        org.junit.Assert.assertEquals("'" + str10 + "' != '" + "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]" + "'", str10, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        org.junit.Assert.assertEquals("'" + str11 + "' != '" + "" + "'", str11, "");
    }

    @Test
    public void test12() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test12");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Company company6 = new com.projeto.backend.model.Company("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", businessType2, "hi!", false, user5);
        com.projeto.backend.model.BusinessType businessType7 = company6.getBusinessType();
        company6.setCnpj("DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
        org.junit.Assert.assertTrue("'" + businessType7 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType7.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
    }

    @Test
    public void test13() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test13");
        com.projeto.backend.dto.LoginRequest loginRequest2 = new com.projeto.backend.dto.LoginRequest("hi!", "");
    }

    @Test
    public void test14() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test14");
        com.projeto.backend.model.BusinessType businessType2 = null;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Company company6 = new com.projeto.backend.model.Company("", "", businessType2, "hi!", true, user5);
        com.projeto.backend.model.User user7 = company6.getUser();
        com.projeto.backend.model.User user8 = company6.getUser();
        org.junit.Assert.assertNull(user7);
        org.junit.Assert.assertNull(user8);
    }

    @Test
    public void test15() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test15");
        java.math.BigDecimal bigDecimal0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances3 = new com.projeto.backend.dto.DashboardResponse.Balances(bigDecimal0, bigDecimal1, bigDecimal2);
        java.math.BigDecimal bigDecimal4 = balances3.personal();
        org.junit.Assert.assertNull(bigDecimal4);
    }

    @Test
    public void test16() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test16");
        com.projeto.backend.model.BusinessType businessType4 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.model.User user7 = null;
        com.projeto.backend.model.Company company8 = new com.projeto.backend.model.Company("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", businessType4, "hi!", false, user7);
        com.projeto.backend.model.User user11 = null;
        com.projeto.backend.model.Company company12 = new com.projeto.backend.model.Company("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", businessType4, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", false, user11);
        com.projeto.backend.model.User user13 = null;
        company12.setUser(user13);
        org.junit.Assert.assertTrue("'" + businessType4 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType4.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
    }

    @Test
    public void test17() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test17");
        com.projeto.backend.model.BusinessType businessType0 = com.projeto.backend.model.BusinessType.COMERCIO;
        org.junit.Assert.assertTrue("'" + businessType0 + "' != '" + com.projeto.backend.model.BusinessType.COMERCIO + "'", businessType0.equals(com.projeto.backend.model.BusinessType.COMERCIO));
    }

    @Test
    public void test18() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test18");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.CategoryType categoryType4 = null;
        com.projeto.backend.model.Context context5 = null;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest8 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal0, localDate1, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType4, context5, uUID6, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.model.CategoryType categoryType9 = expenseRequest8.categoryType();
        java.lang.String str10 = expenseRequest8.paymentMethod();
        org.junit.Assert.assertNull(categoryType9);
        org.junit.Assert.assertEquals("'" + str10 + "' != '" + "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]" + "'", str10, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
    }

    @Test
    public void test19() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test19");
        com.projeto.backend.model.Income income0 = new com.projeto.backend.model.Income();
        java.time.LocalDate localDate1 = null;
        income0.setDate(localDate1);
        income0.setCategory("");
    }

    @Test
    public void test20() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test20");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Company company6 = new com.projeto.backend.model.Company("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", businessType2, "hi!", false, user5);
        company6.setFantasyName("DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        company6.setFantasyName("DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
    }

    @Test
    public void test21() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test21");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.time.LocalDate localDate2 = null;
        com.projeto.backend.model.CategoryType categoryType5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.IncomeResponse incomeResponse8 = new com.projeto.backend.dto.IncomeResponse(uUID0, bigDecimal1, localDate2, "", "hi!", categoryType5, context6, uUID7);
        com.projeto.backend.model.CategoryType categoryType9 = incomeResponse8.categoryType();
        java.lang.String str10 = incomeResponse8.category();
        org.junit.Assert.assertNull(categoryType9);
        org.junit.Assert.assertEquals("'" + str10 + "' != '" + "hi!" + "'", str10, "hi!");
    }

    @Test
    public void test22() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test22");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal3 = null;
        java.math.BigDecimal bigDecimal4 = null;
        java.time.Instant instant5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.BankAccountResponse bankAccountResponse8 = new com.projeto.backend.dto.BankAccountResponse(uUID0, "hi!", "", bigDecimal3, bigDecimal4, instant5, context6, uUID7);
    }

    @Test
    public void test23() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test23");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.CategoryType categoryType4 = null;
        com.projeto.backend.model.Context context5 = null;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest8 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal0, localDate1, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType4, context5, uUID6, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.model.Context context9 = expenseRequest8.context();
        org.junit.Assert.assertNull(context9);
    }

    @Test
    public void test24() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test24");
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.model.Context context3 = null;
        com.projeto.backend.model.User user4 = null;
        com.projeto.backend.model.BankAccount bankAccount5 = new com.projeto.backend.model.BankAccount("hi!", "hi!", bigDecimal2, context3, user4);
        bankAccount5.setFinancialInstitution("DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        java.math.BigDecimal bigDecimal8 = null;
        bankAccount5.setInitialBalance(bigDecimal8);
    }

    @Test
    public void test25() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test25");
        com.projeto.backend.model.Expense expense0 = new com.projeto.backend.model.Expense();
        java.lang.String str1 = expense0.getDescription();
        java.time.LocalDate localDate2 = null;
        expense0.setDate(localDate2);
        java.lang.String str4 = expense0.getPaymentMethod();
        org.junit.Assert.assertNull(str1);
        org.junit.Assert.assertNull(str4);
    }

    @Test
    public void test26() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test26");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.dto.CompanyCreateRequest companyCreateRequest5 = new com.projeto.backend.dto.CompanyCreateRequest("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "", businessType2, "", (java.lang.Boolean) true);
        java.lang.String str6 = companyCreateRequest5.name();
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
        org.junit.Assert.assertEquals("'" + str6 + "' != '" + "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]" + "'", str6, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
    }

    @Test
    public void test27() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test27");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Company company6 = new com.projeto.backend.model.Company("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", businessType2, "hi!", false, user5);
        company6.setName("");
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
    }

    @Test
    public void test28() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test28");
        com.projeto.backend.model.TransactionType transactionType0 = null;
        com.projeto.backend.model.Context context1 = null;
        java.math.BigDecimal bigDecimal3 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal categoryTotal4 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal(transactionType0, context1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal3);
        com.projeto.backend.model.TransactionType transactionType5 = categoryTotal4.type();
        org.junit.Assert.assertNull(transactionType5);
    }

    @Test
    public void test29() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test29");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.dto.CompanyCreateRequest companyCreateRequest5 = new com.projeto.backend.dto.CompanyCreateRequest("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "", businessType2, "", (java.lang.Boolean) true);
        java.lang.Boolean boolean6 = companyCreateRequest5.primaryCompany();
        java.lang.String str7 = companyCreateRequest5.cnpj();
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + true + "'", boolean6 == true);
        org.junit.Assert.assertEquals("'" + str7 + "' != '" + "" + "'", str7, "");
    }

    @Test
    public void test30() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test30");
        java.math.BigDecimal bigDecimal0 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals2 = new com.projeto.backend.dto.DashboardResponse.Withdrawals(bigDecimal0, 10L);
        long long3 = withdrawals2.count();
        org.junit.Assert.assertTrue("'" + long3 + "' != '" + 10L + "'", long3 == 10L);
    }

    @Test
    public void test31() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test31");
        java.time.LocalDate localDate0 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.model.TransactionType transactionType3 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem6 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate0, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal2, transactionType3, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        java.lang.String str7 = csvTransactionPreviewItem6.description();
        org.junit.Assert.assertTrue("'" + transactionType3 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType3.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertEquals("'" + str7 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str7, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
    }

    @Test
    public void test32() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test32");
        java.time.LocalDate localDate0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.Context context2 = null;
        com.projeto.backend.model.TransactionType transactionType3 = null;
        java.util.UUID uUID5 = null;
        com.projeto.backend.dto.DashboardQuery dashboardQuery6 = new com.projeto.backend.dto.DashboardQuery(localDate0, localDate1, context2, transactionType3, "hi!", uUID5);
        java.lang.String str7 = dashboardQuery6.category();
        java.lang.String str8 = dashboardQuery6.toString();
        java.lang.String str9 = dashboardQuery6.category();
        org.junit.Assert.assertEquals("'" + str7 + "' != '" + "hi!" + "'", str7, "hi!");
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str8, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertEquals("'" + str9 + "' != '" + "hi!" + "'", str9, "hi!");
    }

    @Test
    public void test33() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test33");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.dto.CompanyCreateRequest companyCreateRequest5 = new com.projeto.backend.dto.CompanyCreateRequest("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "", businessType2, "", (java.lang.Boolean) true);
        java.lang.Boolean boolean6 = companyCreateRequest5.primaryCompany();
        java.lang.String str7 = companyCreateRequest5.fantasyName();
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + true + "'", boolean6 == true);
        org.junit.Assert.assertEquals("'" + str7 + "' != '" + "" + "'", str7, "");
    }

    @Test
    public void test34() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test34");
        com.projeto.backend.model.BusinessType businessType0 = com.projeto.backend.model.BusinessType.SERVICOS;
        org.junit.Assert.assertTrue("'" + businessType0 + "' != '" + com.projeto.backend.model.BusinessType.SERVICOS + "'", businessType0.equals(com.projeto.backend.model.BusinessType.SERVICOS));
    }

    @Test
    public void test35() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test35");
        com.projeto.backend.dto.DashboardResponse.Period period0 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances1 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary2 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals3 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray4 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList5 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean6 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList5, categoryTotalArray4);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray7 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList8 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean9 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList8, monthlyFlowArray7);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray10 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList11 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean12 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList11, recentTransactionArray10);
        com.projeto.backend.dto.DashboardResponse dashboardResponse13 = new com.projeto.backend.dto.DashboardResponse(period0, balances1, summary2, withdrawals3, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList5, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList8, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList11);
        boolean boolean15 = dashboardResponse13.equals((java.lang.Object) '#');
        com.projeto.backend.dto.DashboardResponse.Period period16 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances17 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary18 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals19 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray20 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList21 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean22 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList21, categoryTotalArray20);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray23 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList24 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean25 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList24, monthlyFlowArray23);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray26 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList27 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean28 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList27, recentTransactionArray26);
        com.projeto.backend.dto.DashboardResponse dashboardResponse29 = new com.projeto.backend.dto.DashboardResponse(period16, balances17, summary18, withdrawals19, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList21, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList24, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList27);
        java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList30 = dashboardResponse29.cashFlow();
        boolean boolean31 = dashboardResponse13.equals((java.lang.Object) dashboardResponse29);
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals32 = dashboardResponse13.withdrawals();
        org.junit.Assert.assertNotNull(categoryTotalArray4);
        org.junit.Assert.assertArrayEquals(categoryTotalArray4, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + false + "'", boolean6 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray7);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray7, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean9 + "' != '" + false + "'", boolean9 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray10);
        org.junit.Assert.assertArrayEquals(recentTransactionArray10, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean12 + "' != '" + false + "'", boolean12 == false);
        org.junit.Assert.assertTrue("'" + boolean15 + "' != '" + false + "'", boolean15 == false);
        org.junit.Assert.assertNotNull(categoryTotalArray20);
        org.junit.Assert.assertArrayEquals(categoryTotalArray20, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean22 + "' != '" + false + "'", boolean22 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray23);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray23, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean25 + "' != '" + false + "'", boolean25 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray26);
        org.junit.Assert.assertArrayEquals(recentTransactionArray26, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean28 + "' != '" + false + "'", boolean28 == false);
        org.junit.Assert.assertNotNull(monthlyFlowList30);
        org.junit.Assert.assertTrue("'" + boolean31 + "' != '" + true + "'", boolean31 == true);
        org.junit.Assert.assertNull(withdrawals32);
    }

    @Test
    public void test36() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test36");
        com.projeto.backend.model.Income income0 = new com.projeto.backend.model.Income();
        com.projeto.backend.model.BankAccount bankAccount1 = income0.getBankAccount();
        com.projeto.backend.model.BankAccount bankAccount2 = income0.getBankAccount();
        org.junit.Assert.assertNull(bankAccount1);
        org.junit.Assert.assertNull(bankAccount2);
    }

    @Test
    public void test37() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test37");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal3 = null;
        java.math.BigDecimal bigDecimal4 = null;
        java.time.Instant instant5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.BankAccountResponse bankAccountResponse8 = new com.projeto.backend.dto.BankAccountResponse(uUID0, "", "", bigDecimal3, bigDecimal4, instant5, context6, uUID7);
        java.math.BigDecimal bigDecimal9 = bankAccountResponse8.initialBalance();
        java.util.UUID uUID10 = bankAccountResponse8.userId();
        org.junit.Assert.assertNull(bigDecimal9);
        org.junit.Assert.assertNull(uUID10);
    }

    @Test
    public void test38() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test38");
        java.util.UUID uUID0 = null;
        java.time.LocalDate localDate1 = null;
        java.math.BigDecimal bigDecimal3 = null;
        com.projeto.backend.model.TransactionType transactionType4 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem7 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal3, transactionType4, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        java.time.LocalDate localDate8 = null;
        com.projeto.backend.model.Context context11 = null;
        java.math.BigDecimal bigDecimal12 = null;
        java.util.UUID uUID13 = null;
        com.projeto.backend.dto.DashboardResponse.RecentTransaction recentTransaction14 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction(uUID0, transactionType4, localDate8, "hi!", "", context11, bigDecimal12, uUID13);
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler15 = new com.projeto.backend.exception.ApiExceptionHandler();
        org.springframework.http.converter.HttpMessageNotReadableException httpMessageNotReadableException16 = null;
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity17 = apiExceptionHandler15.handleHttpMessageNotReadable(httpMessageNotReadableException16);
        boolean boolean18 = recentTransaction14.equals((java.lang.Object) httpMessageNotReadableException16);
        org.junit.Assert.assertTrue("'" + transactionType4 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType4.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertNotNull(strMapResponseEntity17);
        org.junit.Assert.assertTrue("'" + boolean18 + "' != '" + false + "'", boolean18 == false);
    }

    @Test
    public void test39() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test39");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal3 = null;
        java.math.BigDecimal bigDecimal4 = null;
        java.time.Instant instant5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.BankAccountResponse bankAccountResponse8 = new com.projeto.backend.dto.BankAccountResponse(uUID0, "", "", bigDecimal3, bigDecimal4, instant5, context6, uUID7);
        com.projeto.backend.dto.LoginRequest loginRequest11 = new com.projeto.backend.dto.LoginRequest("DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", "");
        boolean boolean12 = bankAccountResponse8.equals((java.lang.Object) "");
        org.junit.Assert.assertTrue("'" + boolean12 + "' != '" + false + "'", boolean12 == false);
    }

    @Test
    public void test40() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test40");
        com.projeto.backend.model.TransactionType transactionType0 = null;
        com.projeto.backend.model.Context context1 = null;
        java.math.BigDecimal bigDecimal3 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal categoryTotal4 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal(transactionType0, context1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal3);
        java.math.BigDecimal bigDecimal5 = categoryTotal4.total();
        com.projeto.backend.dto.DashboardResponse.Period period6 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances7 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary8 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals9 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray10 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList11 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean12 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList11, categoryTotalArray10);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray13 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList14 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean15 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList14, monthlyFlowArray13);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray16 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList17 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean18 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList17, recentTransactionArray16);
        com.projeto.backend.dto.DashboardResponse dashboardResponse19 = new com.projeto.backend.dto.DashboardResponse(period6, balances7, summary8, withdrawals9, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList11, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList14, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList17);
        java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList20 = dashboardResponse19.cashFlow();
        boolean boolean21 = categoryTotal4.equals((java.lang.Object) dashboardResponse19);
        org.junit.Assert.assertNull(bigDecimal5);
        org.junit.Assert.assertNotNull(categoryTotalArray10);
        org.junit.Assert.assertArrayEquals(categoryTotalArray10, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean12 + "' != '" + false + "'", boolean12 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray13);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray13, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean15 + "' != '" + false + "'", boolean15 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray16);
        org.junit.Assert.assertArrayEquals(recentTransactionArray16, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean18 + "' != '" + false + "'", boolean18 == false);
        org.junit.Assert.assertNotNull(monthlyFlowList20);
        org.junit.Assert.assertTrue("'" + boolean21 + "' != '" + false + "'", boolean21 == false);
    }

    @Test
    public void test41() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test41");
        java.util.UUID uUID0 = null;
        java.time.Instant instant5 = null;
        java.time.Instant instant6 = null;
        com.projeto.backend.dto.UserResponse userResponse7 = new com.projeto.backend.dto.UserResponse(uUID0, "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]", "", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]", instant5, instant6);
        java.util.UUID uUID8 = userResponse7.id();
        org.junit.Assert.assertNull(uUID8);
    }

    @Test
    public void test42() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test42");
        com.projeto.backend.model.TransactionType transactionType0 = null;
        com.projeto.backend.model.Context context1 = null;
        java.math.BigDecimal bigDecimal3 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal categoryTotal4 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal(transactionType0, context1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal3);
        com.projeto.backend.model.Context context5 = categoryTotal4.context();
        java.lang.String str6 = categoryTotal4.category();
        org.junit.Assert.assertNull(context5);
        org.junit.Assert.assertEquals("'" + str6 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str6, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
    }

    @Test
    public void test43() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test43");
        java.time.YearMonth yearMonth0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow monthlyFlow3 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow(yearMonth0, bigDecimal1, bigDecimal2);
        java.lang.String str4 = monthlyFlow3.toString();
        org.junit.Assert.assertEquals("'" + str4 + "' != '" + "MonthlyFlow[month=null, income=null, expense=null]" + "'", str4, "MonthlyFlow[month=null, income=null, expense=null]");
    }

    @Test
    public void test44() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test44");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.time.LocalDate localDate2 = null;
        com.projeto.backend.model.CategoryType categoryType5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.IncomeResponse incomeResponse8 = new com.projeto.backend.dto.IncomeResponse(uUID0, bigDecimal1, localDate2, "", "hi!", categoryType5, context6, uUID7);
        com.projeto.backend.model.Context context9 = incomeResponse8.context();
        java.util.UUID uUID10 = incomeResponse8.id();
        org.junit.Assert.assertNull(context9);
        org.junit.Assert.assertNull(uUID10);
    }

    @Test
    public void test45() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test45");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Company company6 = new com.projeto.backend.model.Company("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", businessType2, "hi!", false, user5);
        com.projeto.backend.model.BusinessType businessType7 = company6.getBusinessType();
        com.projeto.backend.model.User user8 = company6.getUser();
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
        org.junit.Assert.assertTrue("'" + businessType7 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType7.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
        org.junit.Assert.assertNull(user8);
    }

    @Test
    public void test46() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test46");
        com.projeto.backend.model.Context context1 = null;
        com.projeto.backend.model.CategoryType categoryType2 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.User user3 = null;
        com.projeto.backend.model.Category category4 = new com.projeto.backend.model.Category("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", context1, categoryType2, user3);
        java.util.UUID uUID5 = category4.getId();
        org.junit.Assert.assertTrue("'" + categoryType2 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType2.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertNull(uUID5);
    }

    @Test
    public void test47() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test47");
        com.projeto.backend.model.Context context1 = null;
        java.util.UUID uUID2 = null;
        com.projeto.backend.model.Context context4 = null;
        com.projeto.backend.model.CategoryType categoryType5 = com.projeto.backend.model.CategoryType.CUSTOM;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.CategoryResponse categoryResponse7 = new com.projeto.backend.dto.CategoryResponse(uUID2, "", context4, categoryType5, uUID6);
        com.projeto.backend.model.User user8 = null;
        com.projeto.backend.model.Category category9 = new com.projeto.backend.model.Category("CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]", context1, categoryType5, user8);
        org.junit.Assert.assertTrue("'" + categoryType5 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType5.equals(com.projeto.backend.model.CategoryType.CUSTOM));
    }

    @Test
    public void test48() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test48");
        com.projeto.backend.model.BusinessType businessType2 = com.projeto.backend.model.BusinessType.INDUSTRIA;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Company company6 = new com.projeto.backend.model.Company("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", businessType2, "hi!", false, user5);
        com.projeto.backend.model.BusinessType businessType7 = company6.getBusinessType();
        company6.setPrimaryCompany(true);
        org.junit.Assert.assertTrue("'" + businessType2 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType2.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
        org.junit.Assert.assertTrue("'" + businessType7 + "' != '" + com.projeto.backend.model.BusinessType.INDUSTRIA + "'", businessType7.equals(com.projeto.backend.model.BusinessType.INDUSTRIA));
    }

    @Test
    public void test49() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test49");
        com.projeto.backend.dto.DatabaseHealthResponse databaseHealthResponse3 = new com.projeto.backend.dto.DatabaseHealthResponse("hi!", "hi!", (long) (-1));
        java.lang.String str4 = databaseHealthResponse3.toString();
        org.junit.Assert.assertEquals("'" + str4 + "' != '" + "DatabaseHealthResponse[status=hi!, database=hi!, latencyMs=-1]" + "'", str4, "DatabaseHealthResponse[status=hi!, database=hi!, latencyMs=-1]");
    }

    @Test
    public void test50() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test50");
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray0 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList1 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean2 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList1, incomeRequestArray0);
        java.math.BigDecimal bigDecimal3 = null;
        java.time.LocalDate localDate4 = null;
        com.projeto.backend.model.CategoryType categoryType7 = null;
        com.projeto.backend.model.Context context8 = null;
        java.util.UUID uUID9 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest11 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal3, localDate4, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType7, context8, uUID9, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray12 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest11 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList13 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean14 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList13, expenseRequestArray12);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest15 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList1, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList13);
        java.util.List<com.projeto.backend.dto.ExpenseRequest> expenseRequestList16 = csvImportConfirmRequest15.expenses();
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray17 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList18 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean19 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList18, incomeRequestArray17);
        java.math.BigDecimal bigDecimal20 = null;
        java.time.LocalDate localDate21 = null;
        com.projeto.backend.model.CategoryType categoryType24 = null;
        com.projeto.backend.model.Context context25 = null;
        java.util.UUID uUID26 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest28 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal20, localDate21, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType24, context25, uUID26, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray29 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest28 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList30 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean31 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList30, expenseRequestArray29);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest32 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList18, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList30);
        java.util.List<com.projeto.backend.dto.ExpenseRequest> expenseRequestList33 = csvImportConfirmRequest32.expenses();
        boolean boolean34 = csvImportConfirmRequest15.equals((java.lang.Object) csvImportConfirmRequest32);
        java.lang.String str35 = csvImportConfirmRequest32.toString();
        org.junit.Assert.assertNotNull(incomeRequestArray0);
        org.junit.Assert.assertArrayEquals(incomeRequestArray0, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean2 + "' != '" + false + "'", boolean2 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray12);
        org.junit.Assert.assertTrue("'" + boolean14 + "' != '" + true + "'", boolean14 == true);
        org.junit.Assert.assertNotNull(expenseRequestList16);
        org.junit.Assert.assertNotNull(incomeRequestArray17);
        org.junit.Assert.assertArrayEquals(incomeRequestArray17, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean19 + "' != '" + false + "'", boolean19 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray29);
        org.junit.Assert.assertTrue("'" + boolean31 + "' != '" + true + "'", boolean31 == true);
        org.junit.Assert.assertNotNull(expenseRequestList33);
        org.junit.Assert.assertTrue("'" + boolean34 + "' != '" + true + "'", boolean34 == true);
        org.junit.Assert.assertEquals("'" + str35 + "' != '" + "CsvImportConfirmRequest[incomes=[], expenses=[ExpenseRequest[amount=null, date=null, description=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], category=hi!, categoryType=null, context=null, bankAccountId=null, paymentMethod=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]" + "'", str35, "CsvImportConfirmRequest[incomes=[], expenses=[ExpenseRequest[amount=null, date=null, description=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], category=hi!, categoryType=null, context=null, bankAccountId=null, paymentMethod=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]");
    }

    @Test
    public void test51() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test51");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler0 = new com.projeto.backend.exception.ApiExceptionHandler();
        org.springframework.http.converter.HttpMessageNotReadableException httpMessageNotReadableException1 = null;
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity2 = apiExceptionHandler0.handleHttpMessageNotReadable(httpMessageNotReadableException1);
        com.projeto.backend.exception.InvalidDpopProofException invalidDpopProofException3 = null;
        // The following exception was thrown during execution in test generation
        try {
            org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity4 = apiExceptionHandler0.handleInvalidDpopProof(invalidDpopProofException3);
            org.junit.Assert.fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"com.projeto.backend.exception.InvalidDpopProofException.getReason()\" because \"exception\" is null");
        } catch (java.lang.NullPointerException e) {
            // Expected exception.
        }
        org.junit.Assert.assertNotNull(strMapResponseEntity2);
    }

    @Test
    public void test52() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test52");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.CategoryType categoryType4 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.Context context5 = null;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.IncomeRequest incomeRequest7 = new com.projeto.backend.dto.IncomeRequest(bigDecimal0, localDate1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", "hi!", categoryType4, context5, uUID6);
        java.lang.String str8 = incomeRequest7.description();
        com.projeto.backend.dto.DashboardResponse.Period period9 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances10 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary11 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals12 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray13 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList14 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean15 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList14, categoryTotalArray13);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray16 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList17 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean18 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList17, monthlyFlowArray16);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray19 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList20 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean21 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList20, recentTransactionArray19);
        com.projeto.backend.dto.DashboardResponse dashboardResponse22 = new com.projeto.backend.dto.DashboardResponse(period9, balances10, summary11, withdrawals12, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList14, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList17, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList20);
        boolean boolean24 = dashboardResponse22.equals((java.lang.Object) '#');
        com.projeto.backend.dto.DashboardResponse.Period period25 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances26 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary27 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals28 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray29 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList30 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean31 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList30, categoryTotalArray29);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray32 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList33 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean34 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList33, monthlyFlowArray32);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray35 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList36 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean37 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList36, recentTransactionArray35);
        com.projeto.backend.dto.DashboardResponse dashboardResponse38 = new com.projeto.backend.dto.DashboardResponse(period25, balances26, summary27, withdrawals28, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList30, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList33, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList36);
        java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList39 = dashboardResponse38.cashFlow();
        boolean boolean40 = dashboardResponse22.equals((java.lang.Object) dashboardResponse38);
        boolean boolean41 = incomeRequest7.equals((java.lang.Object) boolean40);
        org.junit.Assert.assertTrue("'" + categoryType4 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType4.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str8, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertNotNull(categoryTotalArray13);
        org.junit.Assert.assertArrayEquals(categoryTotalArray13, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean15 + "' != '" + false + "'", boolean15 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray16);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray16, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean18 + "' != '" + false + "'", boolean18 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray19);
        org.junit.Assert.assertArrayEquals(recentTransactionArray19, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean21 + "' != '" + false + "'", boolean21 == false);
        org.junit.Assert.assertTrue("'" + boolean24 + "' != '" + false + "'", boolean24 == false);
        org.junit.Assert.assertNotNull(categoryTotalArray29);
        org.junit.Assert.assertArrayEquals(categoryTotalArray29, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean31 + "' != '" + false + "'", boolean31 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray32);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray32, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean34 + "' != '" + false + "'", boolean34 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray35);
        org.junit.Assert.assertArrayEquals(recentTransactionArray35, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean37 + "' != '" + false + "'", boolean37 == false);
        org.junit.Assert.assertNotNull(monthlyFlowList39);
        org.junit.Assert.assertTrue("'" + boolean40 + "' != '" + true + "'", boolean40 == true);
        org.junit.Assert.assertTrue("'" + boolean41 + "' != '" + false + "'", boolean41 == false);
    }

    @Test
    public void test53() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test53");
        com.projeto.backend.exception.InvalidAccessTokenException invalidAccessTokenException0 = new com.projeto.backend.exception.InvalidAccessTokenException();
    }

    @Test
    public void test54() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test54");
        com.projeto.backend.model.Expense expense0 = new com.projeto.backend.model.Expense();
        java.lang.String str1 = expense0.getDescription();
        expense0.setPaymentMethod("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.model.Context context4 = expense0.getContext();
        org.junit.Assert.assertNull(str1);
        org.junit.Assert.assertNull(context4);
    }

    @Test
    public void test55() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test55");
        com.projeto.backend.dto.LoginRequest loginRequest2 = new com.projeto.backend.dto.LoginRequest("", "UserRegistrationResponse[userId=null, token=, createdAt=null]");
    }

    @Test
    public void test56() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test56");
        java.time.LocalDate localDate3 = null;
        java.math.BigDecimal bigDecimal5 = null;
        com.projeto.backend.model.TransactionType transactionType6 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem9 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate3, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal5, transactionType6, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.dto.CsvTransactionPreviewItem[] csvTransactionPreviewItemArray10 = new com.projeto.backend.dto.CsvTransactionPreviewItem[] { csvTransactionPreviewItem9 };
        java.util.ArrayList<com.projeto.backend.dto.CsvTransactionPreviewItem> csvTransactionPreviewItemList11 = new java.util.ArrayList<com.projeto.backend.dto.CsvTransactionPreviewItem>();
        boolean boolean12 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.CsvTransactionPreviewItem>) csvTransactionPreviewItemList11, csvTransactionPreviewItemArray10);
        com.projeto.backend.dto.CsvTransactionPreviewResponse csvTransactionPreviewResponse13 = new com.projeto.backend.dto.CsvTransactionPreviewResponse("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", (int) (byte) 1, (-1), (java.util.List<com.projeto.backend.dto.CsvTransactionPreviewItem>) csvTransactionPreviewItemList11);
        java.lang.String str14 = csvTransactionPreviewResponse13.toString();
        int int15 = csvTransactionPreviewResponse13.totalRows();
        org.junit.Assert.assertTrue("'" + transactionType6 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType6.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertNotNull(csvTransactionPreviewItemArray10);
        org.junit.Assert.assertTrue("'" + boolean12 + "' != '" + true + "'", boolean12 == true);
        org.junit.Assert.assertEquals("'" + str14 + "' != '" + "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]" + "'", str14, "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]");
        org.junit.Assert.assertTrue("'" + int15 + "' != '" + 1 + "'", int15 == 1);
    }

    @Test
    public void test57() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test57");
        java.time.LocalDate localDate0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.Context context2 = null;
        com.projeto.backend.model.TransactionType transactionType3 = null;
        java.util.UUID uUID5 = null;
        com.projeto.backend.dto.DashboardQuery dashboardQuery6 = new com.projeto.backend.dto.DashboardQuery(localDate0, localDate1, context2, transactionType3, "hi!", uUID5);
        java.time.LocalDate localDate7 = dashboardQuery6.endDate();
        com.projeto.backend.model.TransactionType transactionType8 = dashboardQuery6.type();
        org.junit.Assert.assertNull(localDate7);
        org.junit.Assert.assertNull(transactionType8);
    }

    @Test
    public void test58() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test58");
        java.time.LocalDate localDate0 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.model.TransactionType transactionType3 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem6 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate0, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal2, transactionType3, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.model.TransactionType transactionType7 = csvTransactionPreviewItem6.type();
        org.junit.Assert.assertTrue("'" + transactionType3 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType3.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertTrue("'" + transactionType7 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType7.equals(com.projeto.backend.model.TransactionType.INCOME));
    }

    @Test
    public void test59() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test59");
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.model.Context context3 = null;
        com.projeto.backend.model.User user4 = null;
        com.projeto.backend.model.BankAccount bankAccount5 = new com.projeto.backend.model.BankAccount("hi!", "hi!", bigDecimal2, context3, user4);
        bankAccount5.setFinancialInstitution("DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        java.lang.String str8 = bankAccount5.getFinancialInstitution();
        java.lang.String str9 = bankAccount5.getFinancialInstitution();
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str8, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertEquals("'" + str9 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str9, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
    }

    @Test
    public void test60() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test60");
        java.time.YearMonth yearMonth0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow monthlyFlow3 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow(yearMonth0, bigDecimal1, bigDecimal2);
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray4 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList5 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean6 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList5, incomeRequestArray4);
        java.math.BigDecimal bigDecimal7 = null;
        java.time.LocalDate localDate8 = null;
        com.projeto.backend.model.CategoryType categoryType11 = null;
        com.projeto.backend.model.Context context12 = null;
        java.util.UUID uUID13 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest15 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal7, localDate8, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType11, context12, uUID13, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray16 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest15 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList17 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean18 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList17, expenseRequestArray16);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest19 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList5, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList17);
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray20 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList21 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean22 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList21, incomeRequestArray20);
        java.math.BigDecimal bigDecimal23 = null;
        java.time.LocalDate localDate24 = null;
        com.projeto.backend.model.CategoryType categoryType27 = null;
        com.projeto.backend.model.Context context28 = null;
        java.util.UUID uUID29 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest31 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal23, localDate24, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType27, context28, uUID29, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray32 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest31 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList33 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean34 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList33, expenseRequestArray32);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest35 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList21, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList33);
        java.util.List<com.projeto.backend.dto.ExpenseRequest> expenseRequestList36 = csvImportConfirmRequest35.expenses();
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest37 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList5, expenseRequestList36);
        boolean boolean38 = monthlyFlow3.equals((java.lang.Object) expenseRequestList36);
        org.junit.Assert.assertNotNull(incomeRequestArray4);
        org.junit.Assert.assertArrayEquals(incomeRequestArray4, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + false + "'", boolean6 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray16);
        org.junit.Assert.assertTrue("'" + boolean18 + "' != '" + true + "'", boolean18 == true);
        org.junit.Assert.assertNotNull(incomeRequestArray20);
        org.junit.Assert.assertArrayEquals(incomeRequestArray20, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean22 + "' != '" + false + "'", boolean22 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray32);
        org.junit.Assert.assertTrue("'" + boolean34 + "' != '" + true + "'", boolean34 == true);
        org.junit.Assert.assertNotNull(expenseRequestList36);
        org.junit.Assert.assertTrue("'" + boolean38 + "' != '" + false + "'", boolean38 == false);
    }

    @Test
    public void test61() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test61");
        com.projeto.backend.dto.DatabaseHealthResponse databaseHealthResponse3 = new com.projeto.backend.dto.DatabaseHealthResponse("hi!", "hi!", (long) (-1));
        java.lang.String str4 = databaseHealthResponse3.database();
        java.lang.String str5 = databaseHealthResponse3.database();
        org.junit.Assert.assertEquals("'" + str4 + "' != '" + "hi!" + "'", str4, "hi!");
        org.junit.Assert.assertEquals("'" + str5 + "' != '" + "hi!" + "'", str5, "hi!");
    }

    @Test
    public void test62() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test62");
        com.projeto.backend.dto.DashboardResponse.Period period0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.math.BigDecimal bigDecimal2 = null;
        java.math.BigDecimal bigDecimal3 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances4 = new com.projeto.backend.dto.DashboardResponse.Balances(bigDecimal1, bigDecimal2, bigDecimal3);
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler5 = new com.projeto.backend.exception.ApiExceptionHandler();
        org.springframework.http.converter.HttpMessageNotReadableException httpMessageNotReadableException6 = null;
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity7 = apiExceptionHandler5.handleHttpMessageNotReadable(httpMessageNotReadableException6);
        boolean boolean8 = balances4.equals((java.lang.Object) strMapResponseEntity7);
        com.projeto.backend.dto.DashboardResponse.Summary summary9 = null;
        java.math.BigDecimal bigDecimal10 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals12 = new com.projeto.backend.dto.DashboardResponse.Withdrawals(bigDecimal10, (long) 10);
        com.projeto.backend.dto.DashboardResponse.Period period13 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances14 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary15 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals16 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray17 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList18 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean19 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList18, categoryTotalArray17);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray20 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList21 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean22 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList21, monthlyFlowArray20);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray23 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList24 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean25 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList24, recentTransactionArray23);
        com.projeto.backend.dto.DashboardResponse dashboardResponse26 = new com.projeto.backend.dto.DashboardResponse(period13, balances14, summary15, withdrawals16, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList18, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList21, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList24);
        com.projeto.backend.dto.DashboardResponse.Period period27 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances28 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary29 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals30 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray31 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList32 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean33 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList32, categoryTotalArray31);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray34 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList35 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean36 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList35, monthlyFlowArray34);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray37 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList38 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean39 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList38, recentTransactionArray37);
        com.projeto.backend.dto.DashboardResponse dashboardResponse40 = new com.projeto.backend.dto.DashboardResponse(period27, balances28, summary29, withdrawals30, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList32, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList35, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList38);
        java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList41 = dashboardResponse40.cashFlow();
        com.projeto.backend.dto.DashboardResponse.Balances balances42 = dashboardResponse40.balances();
        java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList43 = dashboardResponse40.cashFlow();
        java.util.UUID uUID44 = null;
        java.time.LocalDate localDate45 = null;
        java.math.BigDecimal bigDecimal47 = null;
        com.projeto.backend.model.TransactionType transactionType48 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem51 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate45, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal47, transactionType48, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        java.time.LocalDate localDate52 = null;
        com.projeto.backend.model.Context context55 = null;
        java.math.BigDecimal bigDecimal56 = null;
        java.util.UUID uUID57 = null;
        com.projeto.backend.dto.DashboardResponse.RecentTransaction recentTransaction58 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction(uUID44, transactionType48, localDate52, "hi!", "", context55, bigDecimal56, uUID57);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray59 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] { recentTransaction58 };
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList60 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean61 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList60, recentTransactionArray59);
        com.projeto.backend.dto.DashboardResponse dashboardResponse62 = new com.projeto.backend.dto.DashboardResponse(period0, balances4, summary9, withdrawals12, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList18, monthlyFlowList43, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList60);
        java.lang.String str63 = balances4.toString();
        org.junit.Assert.assertNotNull(strMapResponseEntity7);
        org.junit.Assert.assertTrue("'" + boolean8 + "' != '" + false + "'", boolean8 == false);
        org.junit.Assert.assertNotNull(categoryTotalArray17);
        org.junit.Assert.assertArrayEquals(categoryTotalArray17, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean19 + "' != '" + false + "'", boolean19 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray20);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray20, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean22 + "' != '" + false + "'", boolean22 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray23);
        org.junit.Assert.assertArrayEquals(recentTransactionArray23, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean25 + "' != '" + false + "'", boolean25 == false);
        org.junit.Assert.assertNotNull(categoryTotalArray31);
        org.junit.Assert.assertArrayEquals(categoryTotalArray31, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean33 + "' != '" + false + "'", boolean33 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray34);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray34, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean36 + "' != '" + false + "'", boolean36 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray37);
        org.junit.Assert.assertArrayEquals(recentTransactionArray37, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean39 + "' != '" + false + "'", boolean39 == false);
        org.junit.Assert.assertNotNull(monthlyFlowList41);
        org.junit.Assert.assertNull(balances42);
        org.junit.Assert.assertNotNull(monthlyFlowList43);
        org.junit.Assert.assertTrue("'" + transactionType48 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType48.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertNotNull(recentTransactionArray59);
        org.junit.Assert.assertTrue("'" + boolean61 + "' != '" + true + "'", boolean61 == true);
        org.junit.Assert.assertEquals("'" + str63 + "' != '" + "Balances[company=null, personal=null, total=null]" + "'", str63, "Balances[company=null, personal=null, total=null]");
    }

    @Test
    public void test63() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test63");
        java.util.UUID uUID0 = null;
        java.time.Instant instant5 = null;
        java.time.Instant instant6 = null;
        com.projeto.backend.dto.UserResponse userResponse7 = new com.projeto.backend.dto.UserResponse(uUID0, "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]", "", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]", instant5, instant6);
        java.lang.String str8 = userResponse7.document();
        java.lang.Class<?> wildcardClass9 = userResponse7.getClass();
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]" + "'", str8, "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]");
        org.junit.Assert.assertNotNull(wildcardClass9);
    }

    @Test
    public void test64() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test64");
        java.util.UUID uUID0 = null;
        java.time.Instant instant2 = null;
        com.projeto.backend.dto.UserRegistrationResponse userRegistrationResponse3 = new com.projeto.backend.dto.UserRegistrationResponse(uUID0, "", instant2);
        java.lang.String str4 = userRegistrationResponse3.toString();
        boolean boolean6 = userRegistrationResponse3.equals((java.lang.Object) "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]");
        java.util.UUID uUID7 = userRegistrationResponse3.userId();
        org.junit.Assert.assertEquals("'" + str4 + "' != '" + "UserRegistrationResponse[userId=null, token=, createdAt=null]" + "'", str4, "UserRegistrationResponse[userId=null, token=, createdAt=null]");
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + false + "'", boolean6 == false);
        org.junit.Assert.assertNull(uUID7);
    }

    @Test
    public void test65() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test65");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler0 = new com.projeto.backend.exception.ApiExceptionHandler();
        org.springframework.http.converter.HttpMessageNotReadableException httpMessageNotReadableException1 = null;
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity2 = apiExceptionHandler0.handleHttpMessageNotReadable(httpMessageNotReadableException1);
        com.projeto.backend.exception.BusinessRuleException businessRuleException4 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler5 = new com.projeto.backend.exception.ApiExceptionHandler();
        com.projeto.backend.exception.BusinessRuleException businessRuleException7 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity8 = apiExceptionHandler5.handleConflict((java.lang.RuntimeException) businessRuleException7);
        businessRuleException4.addSuppressed((java.lang.Throwable) businessRuleException7);
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity10 = apiExceptionHandler0.handleConflict((java.lang.RuntimeException) businessRuleException4);
        com.projeto.backend.exception.InvalidDpopProofException invalidDpopProofException11 = null;
        // The following exception was thrown during execution in test generation
        try {
            org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity12 = apiExceptionHandler0.handleInvalidDpopProof(invalidDpopProofException11);
            org.junit.Assert.fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"com.projeto.backend.exception.InvalidDpopProofException.getReason()\" because \"exception\" is null");
        } catch (java.lang.NullPointerException e) {
            // Expected exception.
        }
        org.junit.Assert.assertNotNull(strMapResponseEntity2);
        org.junit.Assert.assertNotNull(strMapResponseEntity8);
        org.junit.Assert.assertNotNull(strMapResponseEntity10);
    }

    @Test
    public void test66() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test66");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler0 = new com.projeto.backend.exception.ApiExceptionHandler();
        org.springframework.http.converter.HttpMessageNotReadableException httpMessageNotReadableException1 = null;
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity2 = apiExceptionHandler0.handleHttpMessageNotReadable(httpMessageNotReadableException1);
        com.projeto.backend.exception.BusinessRuleException businessRuleException4 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler5 = new com.projeto.backend.exception.ApiExceptionHandler();
        com.projeto.backend.exception.BusinessRuleException businessRuleException7 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity8 = apiExceptionHandler5.handleConflict((java.lang.RuntimeException) businessRuleException7);
        businessRuleException4.addSuppressed((java.lang.Throwable) businessRuleException7);
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity10 = apiExceptionHandler0.handleConflict((java.lang.RuntimeException) businessRuleException4);
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler11 = new com.projeto.backend.exception.ApiExceptionHandler();
        com.projeto.backend.exception.BusinessRuleException businessRuleException13 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity14 = apiExceptionHandler11.handleConflict((java.lang.RuntimeException) businessRuleException13);
        com.projeto.backend.exception.BusinessRuleException businessRuleException16 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler17 = new com.projeto.backend.exception.ApiExceptionHandler();
        com.projeto.backend.exception.BusinessRuleException businessRuleException19 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity20 = apiExceptionHandler17.handleConflict((java.lang.RuntimeException) businessRuleException19);
        businessRuleException16.addSuppressed((java.lang.Throwable) businessRuleException19);
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity22 = apiExceptionHandler11.handleConflict((java.lang.RuntimeException) businessRuleException19);
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity23 = apiExceptionHandler0.handleConflict((java.lang.RuntimeException) businessRuleException19);
        org.junit.Assert.assertNotNull(strMapResponseEntity2);
        org.junit.Assert.assertNotNull(strMapResponseEntity8);
        org.junit.Assert.assertNotNull(strMapResponseEntity10);
        org.junit.Assert.assertNotNull(strMapResponseEntity14);
        org.junit.Assert.assertNotNull(strMapResponseEntity20);
        org.junit.Assert.assertNotNull(strMapResponseEntity22);
        org.junit.Assert.assertNotNull(strMapResponseEntity23);
    }

    @Test
    public void test67() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test67");
        com.projeto.backend.model.Context context1 = null;
        com.projeto.backend.model.CategoryType categoryType2 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.User user3 = null;
        com.projeto.backend.model.Category category4 = new com.projeto.backend.model.Category("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", context1, categoryType2, user3);
        com.projeto.backend.model.Context context5 = null;
        category4.setContext(context5);
        com.projeto.backend.model.User user7 = category4.getUser();
        org.junit.Assert.assertTrue("'" + categoryType2 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType2.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertNull(user7);
    }

    @Test
    public void test68() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test68");
        com.projeto.backend.model.TransactionType transactionType0 = null;
        com.projeto.backend.model.Context context1 = null;
        java.math.BigDecimal bigDecimal3 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal categoryTotal4 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal(transactionType0, context1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal3);
        java.math.BigDecimal bigDecimal5 = categoryTotal4.total();
        java.lang.String str6 = categoryTotal4.category();
        org.junit.Assert.assertNull(bigDecimal5);
        org.junit.Assert.assertEquals("'" + str6 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str6, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
    }

    @Test
    public void test69() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test69");
        com.projeto.backend.model.Expense expense0 = new com.projeto.backend.model.Expense();
        java.lang.String str1 = expense0.getDescription();
        com.projeto.backend.model.Context context2 = null;
        expense0.setContext(context2);
        org.junit.Assert.assertNull(str1);
    }

    @Test
    public void test70() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test70");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.CategoryType categoryType4 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.Context context5 = null;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.IncomeRequest incomeRequest7 = new com.projeto.backend.dto.IncomeRequest(bigDecimal0, localDate1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", "hi!", categoryType4, context5, uUID6);
        java.lang.String str8 = incomeRequest7.description();
        com.projeto.backend.dto.DashboardResponse.Period period9 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances10 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary11 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals12 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray13 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList14 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean15 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList14, categoryTotalArray13);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray16 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList17 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean18 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList17, monthlyFlowArray16);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray19 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList20 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean21 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList20, recentTransactionArray19);
        com.projeto.backend.dto.DashboardResponse dashboardResponse22 = new com.projeto.backend.dto.DashboardResponse(period9, balances10, summary11, withdrawals12, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList14, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList17, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList20);
        boolean boolean24 = dashboardResponse22.equals((java.lang.Object) '#');
        boolean boolean25 = incomeRequest7.equals((java.lang.Object) boolean24);
        java.lang.String str26 = incomeRequest7.category();
        org.junit.Assert.assertTrue("'" + categoryType4 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType4.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str8, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertNotNull(categoryTotalArray13);
        org.junit.Assert.assertArrayEquals(categoryTotalArray13, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean15 + "' != '" + false + "'", boolean15 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray16);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray16, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean18 + "' != '" + false + "'", boolean18 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray19);
        org.junit.Assert.assertArrayEquals(recentTransactionArray19, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean21 + "' != '" + false + "'", boolean21 == false);
        org.junit.Assert.assertTrue("'" + boolean24 + "' != '" + false + "'", boolean24 == false);
        org.junit.Assert.assertTrue("'" + boolean25 + "' != '" + false + "'", boolean25 == false);
        org.junit.Assert.assertEquals("'" + str26 + "' != '" + "hi!" + "'", str26, "hi!");
    }

    @Test
    public void test71() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test71");
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler0 = new com.projeto.backend.exception.ApiExceptionHandler();
        com.projeto.backend.exception.BusinessRuleException businessRuleException2 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity3 = apiExceptionHandler0.handleConflict((java.lang.RuntimeException) businessRuleException2);
        jakarta.persistence.EntityNotFoundException entityNotFoundException4 = null;
        // The following exception was thrown during execution in test generation
        try {
            org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity5 = apiExceptionHandler0.handleEntityNotFound(entityNotFoundException4);
            org.junit.Assert.fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"jakarta.persistence.EntityNotFoundException.getMessage()\" because \"exception\" is null");
        } catch (java.lang.NullPointerException e) {
            // Expected exception.
        }
        org.junit.Assert.assertNotNull(strMapResponseEntity3);
    }

    @Test
    public void test72() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test72");
        java.time.LocalDate localDate0 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.model.TransactionType transactionType3 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem6 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate0, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", bigDecimal2, transactionType3, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.model.TransactionType transactionType7 = csvTransactionPreviewItem6.type();
        java.lang.String str8 = csvTransactionPreviewItem6.toString();
        java.lang.String str9 = csvTransactionPreviewItem6.errorMessage();
        java.lang.String str10 = csvTransactionPreviewItem6.errorMessage();
        org.junit.Assert.assertTrue("'" + transactionType3 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType3.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertTrue("'" + transactionType7 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType7.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "CsvTransactionPreviewItem[date=null, description=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]" + "'", str8, "CsvTransactionPreviewItem[date=null, description=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]");
        org.junit.Assert.assertEquals("'" + str9 + "' != '" + "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]" + "'", str9, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        org.junit.Assert.assertEquals("'" + str10 + "' != '" + "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]" + "'", str10, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
    }

    @Test
    public void test73() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test73");
        java.util.UUID uUID0 = null;
        java.time.LocalDate localDate1 = null;
        java.math.BigDecimal bigDecimal3 = null;
        com.projeto.backend.model.TransactionType transactionType4 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem7 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal3, transactionType4, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        java.time.LocalDate localDate8 = null;
        com.projeto.backend.model.Context context11 = null;
        java.math.BigDecimal bigDecimal12 = null;
        java.util.UUID uUID13 = null;
        com.projeto.backend.dto.DashboardResponse.RecentTransaction recentTransaction14 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction(uUID0, transactionType4, localDate8, "hi!", "", context11, bigDecimal12, uUID13);
        java.util.UUID uUID15 = recentTransaction14.bankAccountId();
        java.time.LocalDate localDate16 = recentTransaction14.date();
        org.junit.Assert.assertTrue("'" + transactionType4 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType4.equals(com.projeto.backend.model.TransactionType.INCOME));
        org.junit.Assert.assertNull(uUID15);
        org.junit.Assert.assertNull(localDate16);
    }

    @Test
    public void test74() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test74");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.CategoryType categoryType4 = null;
        com.projeto.backend.model.Context context5 = null;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest8 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal0, localDate1, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType4, context5, uUID6, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        java.math.BigDecimal bigDecimal9 = expenseRequest8.amount();
        java.util.UUID uUID10 = expenseRequest8.bankAccountId();
        com.projeto.backend.exception.ApiExceptionHandler apiExceptionHandler11 = new com.projeto.backend.exception.ApiExceptionHandler();
        com.projeto.backend.exception.BusinessRuleException businessRuleException13 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        org.springframework.http.ResponseEntity<java.util.Map<java.lang.String, java.lang.String>> strMapResponseEntity14 = apiExceptionHandler11.handleConflict((java.lang.RuntimeException) businessRuleException13);
        boolean boolean15 = expenseRequest8.equals((java.lang.Object) strMapResponseEntity14);
        org.junit.Assert.assertNull(bigDecimal9);
        org.junit.Assert.assertNull(uUID10);
        org.junit.Assert.assertNotNull(strMapResponseEntity14);
        org.junit.Assert.assertTrue("'" + boolean15 + "' != '" + false + "'", boolean15 == false);
    }

    @Test
    public void test75() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test75");
        com.projeto.backend.exception.BusinessRuleException businessRuleException1 = new com.projeto.backend.exception.BusinessRuleException("hi!");
        java.lang.String str2 = businessRuleException1.toString();
        org.junit.Assert.assertEquals("'" + str2 + "' != '" + "com.projeto.backend.exception.BusinessRuleException: hi!" + "'", str2, "com.projeto.backend.exception.BusinessRuleException: hi!");
    }

    @Test
    public void test76() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test76");
        com.projeto.backend.model.Context context1 = null;
        com.projeto.backend.model.Context context3 = null;
        com.projeto.backend.model.CategoryType categoryType4 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.User user5 = null;
        com.projeto.backend.model.Category category6 = new com.projeto.backend.model.Category("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", context3, categoryType4, user5);
        com.projeto.backend.model.User user7 = null;
        com.projeto.backend.model.Category category8 = new com.projeto.backend.model.Category("", context1, categoryType4, user7);
        java.util.UUID uUID9 = null;
        com.projeto.backend.model.Context context11 = null;
        com.projeto.backend.model.CategoryType categoryType12 = com.projeto.backend.model.CategoryType.CUSTOM;
        java.util.UUID uUID13 = null;
        com.projeto.backend.dto.CategoryResponse categoryResponse14 = new com.projeto.backend.dto.CategoryResponse(uUID9, "", context11, categoryType12, uUID13);
        category8.setType(categoryType12);
        com.projeto.backend.model.Context context17 = null;
        com.projeto.backend.model.Context context19 = null;
        com.projeto.backend.model.CategoryType categoryType20 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.User user21 = null;
        com.projeto.backend.model.Category category22 = new com.projeto.backend.model.Category("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", context19, categoryType20, user21);
        com.projeto.backend.model.User user23 = null;
        com.projeto.backend.model.Category category24 = new com.projeto.backend.model.Category("", context17, categoryType20, user23);
        category8.setType(categoryType20);
        org.junit.Assert.assertTrue("'" + categoryType4 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType4.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertTrue("'" + categoryType12 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType12.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertTrue("'" + categoryType20 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType20.equals(com.projeto.backend.model.CategoryType.CUSTOM));
    }

    @Test
    public void test77() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test77");
        java.time.LocalDate localDate0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.Context context2 = null;
        com.projeto.backend.model.TransactionType transactionType3 = null;
        java.util.UUID uUID5 = null;
        com.projeto.backend.dto.DashboardQuery dashboardQuery6 = new com.projeto.backend.dto.DashboardQuery(localDate0, localDate1, context2, transactionType3, "hi!", uUID5);
        java.lang.String str7 = dashboardQuery6.category();
        java.lang.String str8 = dashboardQuery6.toString();
        java.time.LocalDate localDate9 = dashboardQuery6.startDate();
        java.time.LocalDate localDate10 = dashboardQuery6.endDate();
        org.junit.Assert.assertEquals("'" + str7 + "' != '" + "hi!" + "'", str7, "hi!");
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str8, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertNull(localDate9);
        org.junit.Assert.assertNull(localDate10);
    }

    @Test
    public void test78() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test78");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.Context context5 = null;
        com.projeto.backend.model.Context context7 = null;
        com.projeto.backend.model.CategoryType categoryType8 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.User user9 = null;
        com.projeto.backend.model.Category category10 = new com.projeto.backend.model.Category("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", context7, categoryType8, user9);
        com.projeto.backend.model.User user11 = null;
        com.projeto.backend.model.Category category12 = new com.projeto.backend.model.Category("", context5, categoryType8, user11);
        com.projeto.backend.model.Context context13 = null;
        java.util.UUID uUID14 = null;
        com.projeto.backend.dto.IncomeRequest incomeRequest15 = new com.projeto.backend.dto.IncomeRequest(bigDecimal0, localDate1, "UserRegistrationResponse[userId=null, token=, createdAt=null]", "Balances[company=null, personal=null, total=null]", categoryType8, context13, uUID14);
        org.junit.Assert.assertTrue("'" + categoryType8 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType8.equals(com.projeto.backend.model.CategoryType.CUSTOM));
    }

    @Test
    public void test79() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test79");
        java.util.UUID uUID0 = null;
        java.time.Instant instant5 = null;
        java.time.Instant instant6 = null;
        com.projeto.backend.dto.UserResponse userResponse7 = new com.projeto.backend.dto.UserResponse(uUID0, "", "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", instant5, instant6);
        java.time.Instant instant8 = userResponse7.createdAt();
        java.lang.String str9 = userResponse7.email();
        org.junit.Assert.assertNull(instant8);
        org.junit.Assert.assertEquals("'" + str9 + "' != '" + "hi!" + "'", str9, "hi!");
    }

    @Test
    public void test80() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test80");
        com.projeto.backend.exception.InvalidCredentialsException invalidCredentialsException0 = new com.projeto.backend.exception.InvalidCredentialsException();
    }

    @Test
    public void test81() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test81");
        com.projeto.backend.model.Expense expense0 = new com.projeto.backend.model.Expense();
        java.lang.String str1 = expense0.getDescription();
        java.lang.String str2 = expense0.getPaymentMethod();
        com.projeto.backend.model.CategoryType categoryType3 = expense0.getCategoryType();
        java.math.BigDecimal bigDecimal4 = expense0.getAmount();
        org.junit.Assert.assertNull(str1);
        org.junit.Assert.assertNull(str2);
        org.junit.Assert.assertNull(categoryType3);
        org.junit.Assert.assertNull(bigDecimal4);
    }

    @Test
    public void test82() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test82");
        java.util.UUID uUID0 = null;
        java.util.UUID uUID1 = null;
        java.util.UUID uUID2 = null;
        java.time.LocalDate localDate3 = null;
        java.math.BigDecimal bigDecimal5 = null;
        com.projeto.backend.model.TransactionType transactionType6 = com.projeto.backend.model.TransactionType.INCOME;
        com.projeto.backend.dto.CsvTransactionPreviewItem csvTransactionPreviewItem9 = new com.projeto.backend.dto.CsvTransactionPreviewItem(localDate3, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", bigDecimal5, transactionType6, false, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        java.time.LocalDate localDate10 = null;
        com.projeto.backend.model.Context context13 = null;
        java.math.BigDecimal bigDecimal14 = null;
        java.util.UUID uUID15 = null;
        com.projeto.backend.dto.DashboardResponse.RecentTransaction recentTransaction16 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction(uUID2, transactionType6, localDate10, "hi!", "", context13, bigDecimal14, uUID15);
        java.time.LocalDate localDate17 = null;
        com.projeto.backend.model.Context context20 = null;
        java.math.BigDecimal bigDecimal21 = null;
        java.util.UUID uUID22 = null;
        com.projeto.backend.dto.DashboardResponse.RecentTransaction recentTransaction23 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction(uUID1, transactionType6, localDate17, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "Balances[company=null, personal=null, total=null]", context20, bigDecimal21, uUID22);
        java.time.LocalDate localDate24 = null;
        com.projeto.backend.model.Context context27 = null;
        java.math.BigDecimal bigDecimal28 = null;
        java.util.UUID uUID29 = null;
        com.projeto.backend.dto.DashboardResponse.RecentTransaction recentTransaction30 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction(uUID0, transactionType6, localDate24, "CsvTransactionPreviewItem[date=null, description=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]", "", context27, bigDecimal28, uUID29);
        org.junit.Assert.assertTrue("'" + transactionType6 + "' != '" + com.projeto.backend.model.TransactionType.INCOME + "'", transactionType6.equals(com.projeto.backend.model.TransactionType.INCOME));
    }

    @Test
    public void test83() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test83");
        java.util.UUID uUID0 = null;
        java.time.Instant instant5 = null;
        java.time.Instant instant6 = null;
        com.projeto.backend.dto.UserResponse userResponse7 = new com.projeto.backend.dto.UserResponse(uUID0, "", "", "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]", "com.projeto.backend.exception.BusinessRuleException: hi!", instant5, instant6);
    }

    @Test
    public void test84() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test84");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.CategoryType categoryType4 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.Context context5 = null;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.IncomeRequest incomeRequest7 = new com.projeto.backend.dto.IncomeRequest(bigDecimal0, localDate1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", "hi!", categoryType4, context5, uUID6);
        java.lang.String str8 = incomeRequest7.description();
        java.time.LocalDate localDate9 = incomeRequest7.date();
        org.junit.Assert.assertTrue("'" + categoryType4 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType4.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertEquals("'" + str8 + "' != '" + "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]" + "'", str8, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]");
        org.junit.Assert.assertNull(localDate9);
    }

    @Test
    public void test85() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test85");
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray0 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList1 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean2 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList1, incomeRequestArray0);
        java.math.BigDecimal bigDecimal3 = null;
        java.time.LocalDate localDate4 = null;
        java.lang.String str5 = "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]";
        java.lang.String str6 = "hi!";
        com.projeto.backend.model.CategoryType categoryType7 = null;
        com.projeto.backend.model.Context context8 = null;
        java.util.UUID uUID9 = null;
        java.lang.String str10 = "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]";
        com.projeto.backend.dto.ExpenseRequest expenseRequest11 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal3, localDate4, str5, str6, categoryType7, context8, uUID9, str10);
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray12 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest11 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList13 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean14 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList13, expenseRequestArray12);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest15 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList1, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList13);
        java.util.List<com.projeto.backend.dto.ExpenseRequest> expenseRequestList16 = csvImportConfirmRequest15.expenses();
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray17 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList18 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean19 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList18, incomeRequestArray17);
        java.math.BigDecimal bigDecimal20 = null;
        java.time.LocalDate localDate21 = null;
        java.lang.String str22 = "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]";
        java.lang.String str23 = "hi!";
        com.projeto.backend.model.CategoryType categoryType24 = null;
        com.projeto.backend.model.Context context25 = null;
        java.util.UUID uUID26 = null;
        java.lang.String str27 = "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]";
        com.projeto.backend.dto.ExpenseRequest expenseRequest28 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal20, localDate21, str22, str23, categoryType24, context25, uUID26, str27);
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray29 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest28 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList30 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean31 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList30, expenseRequestArray29);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest32 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList18, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList30);
        java.util.List<com.projeto.backend.dto.ExpenseRequest> expenseRequestList33 = csvImportConfirmRequest32.expenses();
        boolean boolean34 = csvImportConfirmRequest15.equals((java.lang.Object) csvImportConfirmRequest32);
        java.util.List<com.projeto.backend.dto.ExpenseRequest> expenseRequestList35 = csvImportConfirmRequest32.expenses();
        org.junit.Assert.assertNotNull(incomeRequestArray0);
        org.junit.Assert.assertArrayEquals(incomeRequestArray0, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean2 + "' != '" + false + "'", boolean2 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray12);
        org.junit.Assert.assertTrue("'" + boolean14 + "' != '" + true + "'", boolean14 == true);
        org.junit.Assert.assertNotNull(expenseRequestList16);
        org.junit.Assert.assertNotNull(incomeRequestArray17);
        org.junit.Assert.assertArrayEquals(incomeRequestArray17, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean19 + "' != '" + false + "'", boolean19 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray29);
        org.junit.Assert.assertTrue("'" + boolean31 + "' != '" + true + "'", boolean31 == true);
        org.junit.Assert.assertNotNull(expenseRequestList33);
        org.junit.Assert.assertTrue("'" + boolean34 + "' != '" + true + "'", boolean34 == true);
        org.junit.Assert.assertNotNull(expenseRequestList35);
    }

    @Test
    public void test86() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test86");
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray0 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList1 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean2 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList1, incomeRequestArray0);
        java.math.BigDecimal bigDecimal3 = null;
        java.time.LocalDate localDate4 = null;
        com.projeto.backend.model.CategoryType categoryType7 = null;
        com.projeto.backend.model.Context context8 = null;
        java.util.UUID uUID9 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest11 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal3, localDate4, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType7, context8, uUID9, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray12 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest11 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList13 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean14 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList13, expenseRequestArray12);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest15 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList1, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList13);
        com.projeto.backend.dto.IncomeRequest[] incomeRequestArray16 = new com.projeto.backend.dto.IncomeRequest[] {};
        java.util.ArrayList<com.projeto.backend.dto.IncomeRequest> incomeRequestList17 = new java.util.ArrayList<com.projeto.backend.dto.IncomeRequest>();
        boolean boolean18 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.IncomeRequest>) incomeRequestList17, incomeRequestArray16);
        java.math.BigDecimal bigDecimal19 = null;
        java.time.LocalDate localDate20 = null;
        com.projeto.backend.model.CategoryType categoryType23 = null;
        com.projeto.backend.model.Context context24 = null;
        java.util.UUID uUID25 = null;
        com.projeto.backend.dto.ExpenseRequest expenseRequest27 = new com.projeto.backend.dto.ExpenseRequest(bigDecimal19, localDate20, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]", "hi!", categoryType23, context24, uUID25, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        com.projeto.backend.dto.ExpenseRequest[] expenseRequestArray28 = new com.projeto.backend.dto.ExpenseRequest[] { expenseRequest27 };
        java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest> expenseRequestList29 = new java.util.ArrayList<com.projeto.backend.dto.ExpenseRequest>();
        boolean boolean30 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList29, expenseRequestArray28);
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest31 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList17, (java.util.List<com.projeto.backend.dto.ExpenseRequest>) expenseRequestList29);
        java.util.List<com.projeto.backend.dto.ExpenseRequest> expenseRequestList32 = csvImportConfirmRequest31.expenses();
        com.projeto.backend.dto.CsvImportConfirmRequest csvImportConfirmRequest33 = new com.projeto.backend.dto.CsvImportConfirmRequest((java.util.List<com.projeto.backend.dto.IncomeRequest>) incomeRequestList1, expenseRequestList32);
        java.lang.String str34 = csvImportConfirmRequest33.toString();
        org.junit.Assert.assertNotNull(incomeRequestArray0);
        org.junit.Assert.assertArrayEquals(incomeRequestArray0, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean2 + "' != '" + false + "'", boolean2 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray12);
        org.junit.Assert.assertTrue("'" + boolean14 + "' != '" + true + "'", boolean14 == true);
        org.junit.Assert.assertNotNull(incomeRequestArray16);
        org.junit.Assert.assertArrayEquals(incomeRequestArray16, new com.projeto.backend.dto.IncomeRequest[] {});
        org.junit.Assert.assertTrue("'" + boolean18 + "' != '" + false + "'", boolean18 == false);
        org.junit.Assert.assertNotNull(expenseRequestArray28);
        org.junit.Assert.assertTrue("'" + boolean30 + "' != '" + true + "'", boolean30 == true);
        org.junit.Assert.assertNotNull(expenseRequestList32);
        org.junit.Assert.assertEquals("'" + str34 + "' != '" + "CsvImportConfirmRequest[incomes=[], expenses=[ExpenseRequest[amount=null, date=null, description=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], category=hi!, categoryType=null, context=null, bankAccountId=null, paymentMethod=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]" + "'", str34, "CsvImportConfirmRequest[incomes=[], expenses=[ExpenseRequest[amount=null, date=null, description=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], category=hi!, categoryType=null, context=null, bankAccountId=null, paymentMethod=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]");
    }

    @Test
    public void test87() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test87");
        com.projeto.backend.model.Expense expense0 = new com.projeto.backend.model.Expense();
        java.lang.String str1 = expense0.getDescription();
        expense0.setPaymentMethod("BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        java.lang.String str4 = expense0.getCategory();
        org.junit.Assert.assertNull(str1);
        org.junit.Assert.assertNull(str4);
    }

    @Test
    public void test88() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test88");
        java.util.UUID uUID0 = null;
        com.projeto.backend.model.Context context2 = null;
        com.projeto.backend.model.CategoryType categoryType3 = com.projeto.backend.model.CategoryType.CUSTOM;
        java.util.UUID uUID4 = null;
        com.projeto.backend.dto.CategoryResponse categoryResponse5 = new com.projeto.backend.dto.CategoryResponse(uUID0, "", context2, categoryType3, uUID4);
        com.projeto.backend.dto.DashboardResponse.Period period6 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances7 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary8 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals9 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray10 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList11 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean12 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList11, categoryTotalArray10);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray13 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList14 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean15 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList14, monthlyFlowArray13);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray16 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList17 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean18 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList17, recentTransactionArray16);
        com.projeto.backend.dto.DashboardResponse dashboardResponse19 = new com.projeto.backend.dto.DashboardResponse(period6, balances7, summary8, withdrawals9, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList11, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList14, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList17);
        boolean boolean21 = dashboardResponse19.equals((java.lang.Object) '#');
        com.projeto.backend.dto.DashboardResponse.Period period22 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances23 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary24 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals25 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray26 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList27 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean28 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList27, categoryTotalArray26);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray29 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList30 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean31 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList30, monthlyFlowArray29);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray32 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList33 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean34 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList33, recentTransactionArray32);
        com.projeto.backend.dto.DashboardResponse dashboardResponse35 = new com.projeto.backend.dto.DashboardResponse(period22, balances23, summary24, withdrawals25, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList27, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList30, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList33);
        java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList36 = dashboardResponse35.cashFlow();
        boolean boolean37 = dashboardResponse19.equals((java.lang.Object) dashboardResponse35);
        boolean boolean38 = categoryResponse5.equals((java.lang.Object) dashboardResponse35);
        java.util.UUID uUID39 = categoryResponse5.id();
        org.junit.Assert.assertTrue("'" + categoryType3 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType3.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertNotNull(categoryTotalArray10);
        org.junit.Assert.assertArrayEquals(categoryTotalArray10, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean12 + "' != '" + false + "'", boolean12 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray13);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray13, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean15 + "' != '" + false + "'", boolean15 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray16);
        org.junit.Assert.assertArrayEquals(recentTransactionArray16, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean18 + "' != '" + false + "'", boolean18 == false);
        org.junit.Assert.assertTrue("'" + boolean21 + "' != '" + false + "'", boolean21 == false);
        org.junit.Assert.assertNotNull(categoryTotalArray26);
        org.junit.Assert.assertArrayEquals(categoryTotalArray26, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean28 + "' != '" + false + "'", boolean28 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray29);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray29, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean31 + "' != '" + false + "'", boolean31 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray32);
        org.junit.Assert.assertArrayEquals(recentTransactionArray32, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean34 + "' != '" + false + "'", boolean34 == false);
        org.junit.Assert.assertNotNull(monthlyFlowList36);
        org.junit.Assert.assertTrue("'" + boolean37 + "' != '" + true + "'", boolean37 == true);
        org.junit.Assert.assertTrue("'" + boolean38 + "' != '" + false + "'", boolean38 == false);
        org.junit.Assert.assertNull(uUID39);
    }

    @Test
    public void test89() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test89");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal3 = null;
        java.math.BigDecimal bigDecimal4 = null;
        java.time.Instant instant5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.BankAccountResponse bankAccountResponse8 = new com.projeto.backend.dto.BankAccountResponse(uUID0, "", "", bigDecimal3, bigDecimal4, instant5, context6, uUID7);
        java.math.BigDecimal bigDecimal9 = bankAccountResponse8.initialBalance();
        java.lang.String str10 = bankAccountResponse8.toString();
        java.lang.String str11 = bankAccountResponse8.name();
        java.util.UUID uUID12 = bankAccountResponse8.id();
        java.lang.String str13 = bankAccountResponse8.toString();
        org.junit.Assert.assertNull(bigDecimal9);
        org.junit.Assert.assertEquals("'" + str10 + "' != '" + "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]" + "'", str10, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
        org.junit.Assert.assertEquals("'" + str11 + "' != '" + "" + "'", str11, "");
        org.junit.Assert.assertNull(uUID12);
        org.junit.Assert.assertEquals("'" + str13 + "' != '" + "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]" + "'", str13, "BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]");
    }

    @Test
    public void test90() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test90");
        com.projeto.backend.dto.DashboardResponse.Period period0 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances1 = null;
        com.projeto.backend.dto.DashboardResponse.Summary summary2 = null;
        com.projeto.backend.dto.DashboardResponse.Withdrawals withdrawals3 = null;
        com.projeto.backend.dto.DashboardResponse.CategoryTotal[] categoryTotalArray4 = new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal> categoryTotalList5 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.CategoryTotal>();
        boolean boolean6 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList5, categoryTotalArray4);
        com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] monthlyFlowArray7 = new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow> monthlyFlowList8 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>();
        boolean boolean9 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList8, monthlyFlowArray7);
        com.projeto.backend.dto.DashboardResponse.RecentTransaction[] recentTransactionArray10 = new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {};
        java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction> recentTransactionList11 = new java.util.ArrayList<com.projeto.backend.dto.DashboardResponse.RecentTransaction>();
        boolean boolean12 = java.util.Collections.addAll((java.util.Collection<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList11, recentTransactionArray10);
        com.projeto.backend.dto.DashboardResponse dashboardResponse13 = new com.projeto.backend.dto.DashboardResponse(period0, balances1, summary2, withdrawals3, (java.util.List<com.projeto.backend.dto.DashboardResponse.CategoryTotal>) categoryTotalList5, (java.util.List<com.projeto.backend.dto.DashboardResponse.MonthlyFlow>) monthlyFlowList8, (java.util.List<com.projeto.backend.dto.DashboardResponse.RecentTransaction>) recentTransactionList11);
        java.lang.Class<?> wildcardClass14 = monthlyFlowList8.getClass();
        org.junit.Assert.assertNotNull(categoryTotalArray4);
        org.junit.Assert.assertArrayEquals(categoryTotalArray4, new com.projeto.backend.dto.DashboardResponse.CategoryTotal[] {});
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + false + "'", boolean6 == false);
        org.junit.Assert.assertNotNull(monthlyFlowArray7);
        org.junit.Assert.assertArrayEquals(monthlyFlowArray7, new com.projeto.backend.dto.DashboardResponse.MonthlyFlow[] {});
        org.junit.Assert.assertTrue("'" + boolean9 + "' != '" + false + "'", boolean9 == false);
        org.junit.Assert.assertNotNull(recentTransactionArray10);
        org.junit.Assert.assertArrayEquals(recentTransactionArray10, new com.projeto.backend.dto.DashboardResponse.RecentTransaction[] {});
        org.junit.Assert.assertTrue("'" + boolean12 + "' != '" + false + "'", boolean12 == false);
        org.junit.Assert.assertNotNull(wildcardClass14);
    }

    @Test
    public void test91() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test91");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal3 = null;
        java.math.BigDecimal bigDecimal4 = null;
        java.time.Instant instant5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.BankAccountResponse bankAccountResponse8 = new com.projeto.backend.dto.BankAccountResponse(uUID0, "UserRegistrationResponse[userId=null, token=, createdAt=null]", "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]", bigDecimal3, bigDecimal4, instant5, context6, uUID7);
    }

    @Test
    public void test92() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test92");
        java.math.BigDecimal bigDecimal0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances3 = new com.projeto.backend.dto.DashboardResponse.Balances(bigDecimal0, bigDecimal1, bigDecimal2);
        java.math.BigDecimal bigDecimal4 = balances3.company();
        java.math.BigDecimal bigDecimal5 = balances3.total();
        org.junit.Assert.assertNull(bigDecimal4);
        org.junit.Assert.assertNull(bigDecimal5);
    }

    @Test
    public void test93() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test93");
        java.util.UUID uUID0 = null;
        java.time.Instant instant2 = null;
        com.projeto.backend.dto.UserRegistrationResponse userRegistrationResponse3 = new com.projeto.backend.dto.UserRegistrationResponse(uUID0, "", instant2);
        java.lang.String str4 = userRegistrationResponse3.toString();
        boolean boolean6 = userRegistrationResponse3.equals((java.lang.Object) "CsvTransactionPreviewResponse[originalFileName=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null], totalRows=1, validRows=-1, previewItems=[CsvTransactionPreviewItem[date=null, description=DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null], amount=null, type=INCOME, isValid=false, errorMessage=BankAccountResponse[id=null, name=, financialInstitution=, initialBalance=null, currentBalance=null, initialBalanceUpdatedAt=null, context=null, userId=null]]]]");
        java.lang.String str7 = userRegistrationResponse3.token();
        org.junit.Assert.assertEquals("'" + str4 + "' != '" + "UserRegistrationResponse[userId=null, token=, createdAt=null]" + "'", str4, "UserRegistrationResponse[userId=null, token=, createdAt=null]");
        org.junit.Assert.assertTrue("'" + boolean6 + "' != '" + false + "'", boolean6 == false);
        org.junit.Assert.assertEquals("'" + str7 + "' != '" + "" + "'", str7, "");
    }

    @Test
    public void test94() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test94");
        java.util.UUID uUID0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.time.LocalDate localDate2 = null;
        com.projeto.backend.model.CategoryType categoryType5 = null;
        com.projeto.backend.model.Context context6 = null;
        java.util.UUID uUID7 = null;
        com.projeto.backend.dto.IncomeResponse incomeResponse8 = new com.projeto.backend.dto.IncomeResponse(uUID0, bigDecimal1, localDate2, "", "hi!", categoryType5, context6, uUID7);
        java.util.UUID uUID9 = incomeResponse8.id();
        java.lang.String str10 = incomeResponse8.toString();
        org.junit.Assert.assertNull(uUID9);
        org.junit.Assert.assertEquals("'" + str10 + "' != '" + "IncomeResponse[id=null, amount=null, date=null, description=, category=hi!, categoryType=null, context=null, bankAccountId=null]" + "'", str10, "IncomeResponse[id=null, amount=null, date=null, description=, category=hi!, categoryType=null, context=null, bankAccountId=null]");
    }

    @Test
    public void test95() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test95");
        java.math.BigDecimal bigDecimal0 = null;
        java.math.BigDecimal bigDecimal1 = null;
        java.math.BigDecimal bigDecimal2 = null;
        com.projeto.backend.dto.DashboardResponse.Balances balances3 = new com.projeto.backend.dto.DashboardResponse.Balances(bigDecimal0, bigDecimal1, bigDecimal2);
        java.math.BigDecimal bigDecimal4 = balances3.total();
        org.junit.Assert.assertNull(bigDecimal4);
    }

    @Test
    public void test96() throws Throwable {
        if (debug)
            System.out.format("%n%s%n", "RandoopRegressionTest0.test96");
        java.math.BigDecimal bigDecimal0 = null;
        java.time.LocalDate localDate1 = null;
        com.projeto.backend.model.CategoryType categoryType4 = com.projeto.backend.model.CategoryType.CUSTOM;
        com.projeto.backend.model.Context context5 = null;
        java.util.UUID uUID6 = null;
        com.projeto.backend.dto.IncomeRequest incomeRequest7 = new com.projeto.backend.dto.IncomeRequest(bigDecimal0, localDate1, "DashboardQuery[startDate=null, endDate=null, context=null, type=null, category=hi!, bankAccountId=null]", "hi!", categoryType4, context5, uUID6);
        java.util.UUID uUID8 = incomeRequest7.bankAccountId();
        java.lang.String str9 = incomeRequest7.category();
        java.lang.String str10 = incomeRequest7.category();
        org.junit.Assert.assertTrue("'" + categoryType4 + "' != '" + com.projeto.backend.model.CategoryType.CUSTOM + "'", categoryType4.equals(com.projeto.backend.model.CategoryType.CUSTOM));
        org.junit.Assert.assertNull(uUID8);
        org.junit.Assert.assertEquals("'" + str9 + "' != '" + "hi!" + "'", str9, "hi!");
        org.junit.Assert.assertEquals("'" + str10 + "' != '" + "hi!" + "'", str10, "hi!");
    }
}

