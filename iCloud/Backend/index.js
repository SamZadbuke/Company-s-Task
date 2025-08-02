// index.js
const express = require("express");
const cors = require("cors");
const qrcode = require("qrcode");

const app = express();
app.use(cors());

const PORT = 5000;

// Update this with your actual Keycloak login URL
const keycloakLoginUrl = "http://localhost:8080/realms/your-realm/protocol/openid-connect/auth?client_id=your-client&response_type=code&scope=openid&redirect_uri=yourapp://callback";

app.get("/generate-qr", async (req, res) => {
  try {
    const qrImage = await qrcode.toDataURL(keycloakLoginUrl);
    res.json({ qrImage, loginUrl: keycloakLoginUrl });
  } catch (err) {
    res.status(500).json({ error: "Failed to generate QR code" });
  }
});

app.listen(PORT, () => {
  console.log(`Server running at http://localhost:${PORT}`);
});
