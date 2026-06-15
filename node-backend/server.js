require("dotenv").config();

const cors = require("cors");
const express = require("express");
const jwt = require("jsonwebtoken");
const mongoose = require("mongoose");

const app = express();
const port = process.env.PORT || 3001;
const mongoUri = process.env.MONGODB_URI || "mongodb://127.0.0.1:27017/settings_config_mongo";
const jwtSecret = process.env.JWT_SECRET || "change-this-demo-secret-change-this-demo-secret";

app.use(cors({ origin: process.env.CORS_ORIGIN || "http://localhost:8000" }));
app.use(express.json());

const changeRequestSchema = new mongoose.Schema(
  {
    title: { type: String, required: true, trim: true, maxlength: 120 },
    applicationCode: { type: String, required: true, trim: true, uppercase: true, maxlength: 40 },
    settingKey: { type: String, required: true, trim: true, maxlength: 120 },
    requestedValue: { type: String, required: true, trim: true, maxlength: 500 },
    reason: { type: String, required: true, trim: true, maxlength: 500 },
    status: {
      type: String,
      enum: ["PENDING", "APPROVED", "REJECTED", "IMPLEMENTED"],
      default: "PENDING",
      index: true
    },
    requestedBy: {
      email: { type: String, required: true },
      name: { type: String, required: true },
      role: { type: String, required: true }
    },
    decisionBy: {
      email: String,
      name: String,
      role: String
    },
    decisionNote: { type: String, trim: true, maxlength: 300 }
  },
  { timestamps: true, collection: "change_requests" }
);

const ChangeRequest = mongoose.model("ChangeRequest", changeRequestSchema);

function authenticate(req, res, next) {
  const header = req.header("Authorization");
  if (!header || !header.startsWith("Bearer ")) {
    return res.status(401).json({ message: "Missing bearer token" });
  }

  try {
    req.user = jwt.verify(header.slice(7), jwtSecret);
    return next();
  } catch (error) {
    return res.status(401).json({ message: "Invalid token" });
  }
}

function requireRole(...roles) {
  return (req, res, next) => {
    if (!roles.includes(req.user.role)) {
      return res.status(403).json({ message: "Role is not allowed for this operation" });
    }
    return next();
  };
}

function toResponse(doc) {
  const item = doc.toObject({ versionKey: false });
  item.id = item._id.toString();
  delete item._id;
  return item;
}

app.get("/health", (req, res) => {
  res.json({ status: "UP", service: "node-backend", database: mongoose.connection.readyState === 1 ? "UP" : "DOWN" });
});

app.get("/api/change-requests", authenticate, async (req, res, next) => {
  try {
    const requests = await ChangeRequest.find().sort({ createdAt: -1 }).limit(50);
    res.json(requests.map(toResponse));
  } catch (error) {
    next(error);
  }
});

app.post("/api/change-requests", authenticate, requireRole("ADMIN", "CONFIG_MANAGER"), async (req, res, next) => {
  try {
    const request = await ChangeRequest.create({
      title: req.body.title,
      applicationCode: req.body.applicationCode,
      settingKey: req.body.settingKey,
      requestedValue: req.body.requestedValue,
      reason: req.body.reason,
      requestedBy: {
        email: req.user.sub,
        name: req.user.name,
        role: req.user.role
      }
    });
    res.status(201).json(toResponse(request));
  } catch (error) {
    next(error);
  }
});

app.put("/api/change-requests/:id/status", authenticate, requireRole("ADMIN"), async (req, res, next) => {
  try {
    const status = String(req.body.status || "").toUpperCase();
    if (!["APPROVED", "REJECTED", "IMPLEMENTED"].includes(status)) {
      return res.status(400).json({ message: "Status must be APPROVED, REJECTED, or IMPLEMENTED" });
    }

    const request = await ChangeRequest.findByIdAndUpdate(
      req.params.id,
      {
        status,
        decisionNote: req.body.decisionNote || "",
        decisionBy: {
          email: req.user.sub,
          name: req.user.name,
          role: req.user.role
        }
      },
      { new: true, runValidators: true }
    );

    if (!request) {
      return res.status(404).json({ message: "Change request not found" });
    }
    res.json(toResponse(request));
  } catch (error) {
    next(error);
  }
});

app.delete("/api/change-requests/:id", authenticate, requireRole("ADMIN"), async (req, res, next) => {
  try {
    const request = await ChangeRequest.findByIdAndDelete(req.params.id);
    if (!request) {
      return res.status(404).json({ message: "Change request not found" });
    }
    res.status(204).send();
  } catch (error) {
    next(error);
  }
});

app.use((error, req, res, next) => {
  if (error.name === "ValidationError" || error.name === "CastError") {
    return res.status(400).json({ message: error.message });
  }
  return res.status(500).json({ message: "Node backend error", detail: error.message });
});

mongoose
  .connect(mongoUri)
  .then(() => {
    app.listen(port, () => {
      console.log(`Node backend running on http://localhost:${port}`);
    });
  })
  .catch(error => {
    console.error("MongoDB connection failed", error);
    process.exit(1);
  });
