package io.qualitystack.selenium.apps.rideroundtrip.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import lombok.Getter;
import io.qualitystack.selenium.framework.pages.BasePage;

/**
 * Page object for payer selection and payment details.
 */
public class TripPaymentPage extends BasePage
{
    @FindBy(xpath ="//p[contains(text(),'You selected a Lyft for this trip. The payer type')]")
    private @Getter  WebElement lyftMessage;
    @FindBy(xpath ="//select[@id='payer_payer_type']")
    private @Getter  WebElement payerType;
    @FindBy(xpath ="//select[@id='payer_program_id']")
    private @Getter  WebElement facilityProgram;
    @FindBy(xpath ="/html[1]/body[1]/div[1]/div[3]/form[1]/div[7]/p[1]")
    private @Getter  WebElement facilityNotes;
    @FindBy(xpath ="//input[@placeholder='E.g. Aetna Better Health']")
    private @Getter  WebElement planName;
    @FindBy(xpath ="//input[@name='payer[medicaid_id]']")
    private @Getter  WebElement medicaidID;
    @FindBy(xpath ="//input[@name='payer[zipcode]']")
    private @Getter  WebElement zipcode;
    @FindBy(xpath ="//input[@id='payer_email']")
    private @Getter  WebElement patientEmail;
    @FindBy(xpath ="//input[@id='payer_card_name']")
    private @Getter  WebElement cardName;
    @FindBy(xpath ="//div[@id='payer-card-number']")
    private @Getter  WebElement cardNumber;
    @FindBy(xpath ="//div[@id='payer-card-expiry']")
    private @Getter  WebElement cardExpiry;
    @FindBy(xpath ="//div[@id='payer-card-cvc']")
    private @Getter  WebElement cardCVC;
    @FindBy(xpath ="//input[@name='payer[carrier]']")
    private @Getter  WebElement carrier;
    @FindBy(xpath ="//input[@name='payer[plan_type]']")
    private @Getter  WebElement planType;
    @FindBy(xpath ="//input[@name='payer[private_id]']")
    private @Getter  WebElement insuranceID;
    @FindBy(xpath = "//button[@id='payer_validator']")
    private @Getter WebElement continuebtn;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[3]/form[1]/div[13]/a[1]")
    private @Getter WebElement backbtn;


    /**
     * Binds the page object to the active browser session.
     */
    public TripPaymentPage(WebDriver driver)
    {
        super(driver);
    }

    /** Selects a payer option by its visible label. */
    public void selectPayerType(String payerType)
    {
        selectByVisibleText(this.payerType, payerType, "payer type");
    }

    /** Selects a payer option by its zero-based index. */
    public void selectPayerType(int index)
    {
        selectByIndex(this.payerType, index, "payer type");
    }

    /** Selects the facility program by its zero-based index. */
    public void selectFacilityProgram(int index)
    {
        selectByIndex(facilityProgram, index, "facility program");
    }

    /** Enters the configured Medicaid plan name. */
    public void enterPlanName(String value)
    {
        type(planName, value, "plan name");
    }

    /** Enters the Medicaid identifier. */
    public void enterMedicaidId(String value)
    {
        type(medicaidID, value, "Medicaid identifier");
    }

    /** Enters the payer ZIP code. */
    public void enterZipcode(String value)
    {
        type(zipcode, value, "payer ZIP code");
    }

    /** Enters the patient email used by the payment form. */
    public void enterPatientEmail(String value)
    {
        type(patientEmail, value, "patient email");
    }

    /** Enters the payment cardholder name. */
    public void enterCardName(String value)
    {
        type(cardName, value, "payment cardholder name");
    }

    /** Enters the payment card number without logging its value. */
    public void enterCardNumber(String value)
    {
        type(cardNumber, value, "payment card number");
    }

    /** Enters the payment card expiration without logging its value. */
    public void enterCardExpiry(String value)
    {
        type(cardExpiry, value, "payment card expiration");
    }

    /** Enters the payment card security code without logging its value. */
    public void enterCardCvc(String value)
    {
        type(cardCVC, value, "payment card security code");
    }

    /** Enters the insurance carrier. */
    public void enterCarrier(String value)
    {
        type(carrier, value, "insurance carrier");
    }

    /** Enters the insurance plan type. */
    public void enterPlanType(String value)
    {
        type(planType, value, "insurance plan type");
    }

    /** Enters the private insurance identifier. */
    public void enterInsuranceId(String value)
    {
        type(insuranceID, value, "insurance identifier");
    }

    /** Continues from payer and payment details. */
    public void continueToNextStep()
    {
        click(continuebtn, "continue payment button");
    }


    public WebElement getPayerType() {
        return payerType;
    }


    public void setPayerType(WebElement payerType) {
        this.payerType = payerType;
    }


    public WebElement getFacilityProgram() {
        return facilityProgram;
    }


    public void setFacilityProgram(WebElement facilityProgram) {
        this.facilityProgram = facilityProgram;
    }


    public WebElement getPlanName() {
        return planName;
    }


    public void setPlanName(WebElement planName) {
        this.planName = planName;
    }


    public WebElement getMedicaidID() {
        return medicaidID;
    }


    public void setMedicaidID(WebElement medicaidID) {
        this.medicaidID = medicaidID;
    }


    public WebElement getZipcode() {
        return zipcode;
    }


    public void setZipcode(WebElement zipcode) {
        this.zipcode = zipcode;
    }


    public WebElement getPatientEmail() {
        return patientEmail;
    }


    public void setPatientEmail(WebElement patientEmail) {
        this.patientEmail = patientEmail;
    }


    public WebElement getCardName() {
        return cardName;
    }


    public void setCardName(WebElement cardName) {
        this.cardName = cardName;
    }


    public WebElement getCardNumber() {
        return cardNumber;
    }


    public void setCardNumber(WebElement cardNumber) {
        this.cardNumber = cardNumber;
    }


    public WebElement getCardExpiry() {
        return cardExpiry;
    }


    public void setCardExpiry(WebElement cardExpiry) {
        this.cardExpiry = cardExpiry;
    }


    public WebElement getCardCVC() {
        return cardCVC;
    }


    public void setCardCVC(WebElement cardCVC) {
        this.cardCVC = cardCVC;
    }


    public WebElement getCarrier() {
        return carrier;
    }


    public void setCarrier(WebElement carrier) {
        this.carrier = carrier;
    }


    public WebElement getPlanType() {
        return planType;
    }


    public void setPlanType(WebElement planType) {
        this.planType = planType;
    }


    public WebElement getInsuranceID() {
        return insuranceID;
    }


    public void setInsuranceID(WebElement insuranceID) {
        this.insuranceID = insuranceID;
    }


    public WebElement getContinuebtn() {
        return continuebtn;
    }


    public void setContinuebtn(WebElement continuebtn) {
        this.continuebtn = continuebtn;
    }

}
