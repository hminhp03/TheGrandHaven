package com.grandhaven.dto.response;

/**
 * Một khách lưu trú trong booking khi check-in: tên đã nhập lúc đặt và tờ khai được lập sau khi lễ tân kiểm tra giấy tờ.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public class GuestSlotDto {
    private int number;
    private String expectedName;
    private boolean child;
    private DeclarationDto declaration;

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
    /** Tên khách đã nhập lúc đặt, không kèm danh xưng; null nếu booking không liệt kê khách này. */
    public String getExpectedName() { return expectedName; }
    public void setExpectedName(String expectedName) { this.expectedName = expectedName; }
    public boolean isChild() { return child; }
    public void setChild(boolean child) { this.child = child; }
    /** Tờ khai lưu trú của khách; null nếu khách chưa hoàn tất khai báo. */
    public DeclarationDto getDeclaration() { return declaration; }
    public void setDeclaration(DeclarationDto declaration) { this.declaration = declaration; }
    public boolean isDeclared() { return declaration != null; }
}
