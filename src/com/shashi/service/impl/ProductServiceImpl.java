package com.shashi.service.impl;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shashi.beans.DemandBean;
import com.shashi.beans.ProductBean;
import com.shashi.service.ProductService;
import com.shashi.utility.DBUtil;
import com.shashi.utility.IDUtil;
import com.shashi.utility.MailMessage;

public class ProductServiceImpl implements ProductService {

	@Override
	public String addProduct(String prodName, String prodType, String prodInfo, double prodPrice, int prodQuantity,
			InputStream prodImage) {
		String prodId = IDUtil.generateId();
		ProductBean product = new ProductBean(prodId, prodName, prodType, prodInfo, prodPrice, prodQuantity, prodImage);
		return addProduct(product);
	}

	@Override
	public String addProduct(ProductBean product) {
		String status = "Product Registration Failed!";

		if (product.getProdId() == null)
			product.setProdId(IDUtil.generateId());

		String sql = "INSERT INTO product (pid, pname, ptype, pinfo, pprice, pquantity, image) VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("addProduct: DB connection is null");
				return "Error: Database connection failed";
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, product.getProdId());
				ps.setString(2, product.getProdName());
				ps.setString(3, product.getProdType());
				ps.setString(4, product.getProdInfo());
				ps.setDouble(5, product.getProdPrice());
				ps.setInt(6, product.getProdQuantity());
				ps.setBlob(7, product.getProdImage());

				int k = ps.executeUpdate();

				if (k > 0) {
					status = "Product Added Successfully with Product Id: " + product.getProdId();
				} else {
					status = "Product Updation Failed!";
				}
			}

		} catch (SQLException e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public String removeProduct(String prodId) {
		String status = "Product Removal Failed!";

		String sql1 = "DELETE FROM product WHERE pid = ?";
		String sql2 = "DELETE FROM usercart WHERE prodid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("removeProduct: DB connection is null");
				return "Error: Database connection failed";
			}

			try (PreparedStatement ps = con.prepareStatement(sql1)) {
				ps.setString(1, prodId);
				int k = ps.executeUpdate();

				if (k > 0) {
					status = "Product Removed Successfully!";

					try (PreparedStatement ps2 = con.prepareStatement(sql2)) {
						ps2.setString(1, prodId);
						ps2.executeUpdate();
					}
				}
			}

		} catch (SQLException e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public String updateProduct(ProductBean prevProduct, ProductBean updatedProduct) {
		String status = "Product Updation Failed!";

		if (!prevProduct.getProdId().equals(updatedProduct.getProdId())) {
			return "Both Products are Different, Updation Failed!";
		}

		String sql = "UPDATE product SET pname = ?, ptype = ?, pinfo = ?, pprice = ?, pquantity = ?, image = ? WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("updateProduct: DB connection is null");
				return "Error: Database connection failed";
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, updatedProduct.getProdName());
				ps.setString(2, updatedProduct.getProdType());
				ps.setString(3, updatedProduct.getProdInfo());
				ps.setDouble(4, updatedProduct.getProdPrice());
				ps.setInt(5, updatedProduct.getProdQuantity());
				ps.setBlob(6, updatedProduct.getProdImage());
				ps.setString(7, prevProduct.getProdId());

				int k = ps.executeUpdate();

				if (k > 0)
					status = "Product Updated Successfully!";
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public String updateProductPrice(String prodId, double updatedPrice) {
		String status = "Price Updation Failed!";

		String sql = "UPDATE product SET pprice = ? WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("updateProductPrice: DB connection is null");
				return "Error: Database connection failed";
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setDouble(1, updatedPrice);
				ps.setString(2, prodId);

				int k = ps.executeUpdate();

				if (k > 0)
					status = "Price Updated Successfully!";
			}

		} catch (SQLException e) {
			status = "Error: " + e.getMessage();
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public List<ProductBean> getAllProducts() {
		List<ProductBean> products = new ArrayList<>();

		String sql = "SELECT * FROM product";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("getAllProducts: DB connection is null");
				return products; // retourne liste vide si pas de connexion
			}

			try (PreparedStatement ps = con.prepareStatement(sql);
					ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					ProductBean product = new ProductBean();
					product.setProdId(rs.getString(1));
					product.setProdName(rs.getString(2));
					product.setProdType(rs.getString(3));
					product.setProdInfo(rs.getString(4));
					product.setProdPrice(rs.getDouble(5));
					product.setProdQuantity(rs.getInt(6));
					product.setProdImage(rs.getAsciiStream(7));
					products.add(product);
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return products;
	}

	@Override
	public List<ProductBean> getAllProductsByType(String type) {
		List<ProductBean> products = new ArrayList<>();

		String sql = "SELECT * FROM product WHERE LOWER(ptype) LIKE ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("getAllProductsByType: DB connection is null");
				return products;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, "%" + (type == null ? "" : type.toLowerCase()) + "%");

				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						ProductBean product = new ProductBean();
						product.setProdId(rs.getString(1));
						product.setProdName(rs.getString(2));
						product.setProdType(rs.getString(3));
						product.setProdInfo(rs.getString(4));
						product.setProdPrice(rs.getDouble(5));
						product.setProdQuantity(rs.getInt(6));
						product.setProdImage(rs.getAsciiStream(7));
						products.add(product);
					}
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return products;
	}

	@Override
	public List<ProductBean> searchAllProducts(String search) {
		List<ProductBean> products = new ArrayList<>();

		String sql = "SELECT * FROM product WHERE LOWER(ptype) LIKE ? OR LOWER(pname) LIKE ? OR LOWER(pinfo) LIKE ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("searchAllProducts: DB connection is null");
				return products;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				String s = "%" + (search == null ? "" : search.toLowerCase()) + "%";
				ps.setString(1, s);
				ps.setString(2, s);
				ps.setString(3, s);

				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						ProductBean product = new ProductBean();
						product.setProdId(rs.getString(1));
						product.setProdName(rs.getString(2));
						product.setProdType(rs.getString(3));
						product.setProdInfo(rs.getString(4));
						product.setProdPrice(rs.getDouble(5));
						product.setProdQuantity(rs.getInt(6));
						product.setProdImage(rs.getAsciiStream(7));
						products.add(product);
					}
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return products;
	}

	@Override
	public byte[] getImage(String prodId) {
		byte[] image = null;
		String sql = "SELECT image FROM product WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("getImage: DB connection is null");
				return null;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, prodId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						image = rs.getBytes("image");
					}
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return image;
	}

	@Override
	public ProductBean getProductDetails(String prodId) {
		ProductBean product = null;
		String sql = "SELECT * FROM product WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("getProductDetails: DB connection is null");
				return null;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, prodId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						product = new ProductBean();
						product.setProdId(rs.getString(1));
						product.setProdName(rs.getString(2));
						product.setProdType(rs.getString(3));
						product.setProdInfo(rs.getString(4));
						product.setProdPrice(rs.getDouble(5));
						product.setProdQuantity(rs.getInt(6));
						product.setProdImage(rs.getAsciiStream(7));
					}
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return product;
	}

	@Override
	public String updateProductWithoutImage(String prevProductId, ProductBean updatedProduct) {
		String status = "Product Updation Failed!";

		if (!prevProductId.equals(updatedProduct.getProdId())) {
			return "Both Products are Different, Updation Failed!";
		}

		int prevQuantity = new ProductServiceImpl().getProductQuantity(prevProductId);
		String sql = "UPDATE product SET pname = ?, ptype = ?, pinfo = ?, pprice = ?, pquantity = ? WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("updateProductWithoutImage: DB connection is null");
				return "Error: Database connection failed";
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, updatedProduct.getProdName());
				ps.setString(2, updatedProduct.getProdType());
				ps.setString(3, updatedProduct.getProdInfo());
				ps.setDouble(4, updatedProduct.getProdPrice());
				ps.setInt(5, updatedProduct.getProdQuantity());
				ps.setString(6, prevProductId);

				int k = ps.executeUpdate();

				if ((k > 0) && (prevQuantity < updatedProduct.getProdQuantity())) {
					status = "Product Updated Successfully!";
					List<DemandBean> demandList = new DemandServiceImpl().haveDemanded(prevProductId);

					for (DemandBean demand : demandList) {
						String userFName = new UserServiceImpl().getFName(demand.getUserName());
						try {
							MailMessage.productAvailableNow(demand.getUserName(), userFName,
									updatedProduct.getProdName(), prevProductId);
						} catch (Exception e) {
							System.out.println("Mail Sending Failed: " + e.getMessage());
						}
						boolean flag = new DemandServiceImpl().removeProduct(demand.getUserName(), prevProductId);

						if (flag)
							status += " And Mail Send to the customers who were waiting for this product!";
					}
				} else if (k > 0)
					status = "Product Updated Successfully!";
				else
					status = "Product Not available in the store!";
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return status;
	}

	@Override
	public double getProductPrice(String prodId) {
		double price = 0;
		String sql = "SELECT pprice FROM product WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("getProductPrice: DB connection is null");
				return price;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, prodId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						price = rs.getDouble("pprice");
					}
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return price;
	}

	@Override
	public boolean sellNProduct(String prodId, int n) {
		boolean flag = false;
		String sql = "UPDATE product SET pquantity = (pquantity - ?) WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("sellNProduct: DB connection is null");
				return false;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, n);
				ps.setString(2, prodId);

				int k = ps.executeUpdate();
				if (k > 0)
					flag = true;
			}

		} catch (SQLException e) {
			e.printStackTrace();
			flag = false;
		}

		return flag;
	}

	@Override
	public int getProductQuantity(String prodId) {
		int quantity = 0;
		String sql = "SELECT pquantity FROM product WHERE pid = ?";

		try (Connection con = DBUtil.provideConnection()) {

			if (con == null) {
				System.err.println("getProductQuantity: DB connection is null");
				return quantity;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, prodId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						quantity = rs.getInt("pquantity");
					}
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return quantity;
	}

}
