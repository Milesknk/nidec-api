package th.co.pentasol.pcs.purchase.util;

public enum MnumberType {
	IMPORTPURCHASE("IMP_PUR"),
	IMPORTMATERIAL("IMP_MAT"),
	IMPORTKITTING("IMP_KIT"),
	ADJUSTLOT("ADJUST"),
	PURCHASEPLAN("PUR_DATA_MANUAL"),  
	
    STOCKMOVE("STOCK_MOVE");                          // create by pae on 06-02-2023
    private String toString;

	MnumberType() {
    }

	MnumberType(String toString) {
        this.toString = toString;
    }

    @Override
    public String toString() {
        return ((this.toString != null) ? this.toString : super.toString());
    }
}
