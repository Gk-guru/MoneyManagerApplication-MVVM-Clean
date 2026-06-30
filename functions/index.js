const { onCall } = require("firebase-functions/https");
const admin = require("firebase-admin");

admin.initializeApp();

exports.sendNotification = onCall(async (request) => {
    const data = request.data;

    const token = data.token;
    const amount = data.amount;

    const message = {
        notification: {
            title: "Money Reminder",
            body: `Amount :- ₹${amount}`
        },
        token: token
    };

    try {
        const response = await admin.messaging().send(message);

        return {
            success: true,
            response: response
        };
    } catch (error) {
        return {
            success: false,
            error: error.message
        };
    }
});