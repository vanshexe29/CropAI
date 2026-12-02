import torch
from torchvision import models, transforms
from PIL import Image
import torch.nn as nn
import os
import sys
DATA_DIR = r"C:\Users\User\Desktop\CropAI-AI\Dataset\Plantvillage\Raw\Color"
MODEL_PATH = r"C:\Users\User\Desktop\CropAI-AI\Model\plant_disease_model.pth"

transform = transforms.Compose([
    transforms.Resize((224, 224)),
    transforms.ToTensor()
])
class_names = sorted(
    [
        d for d in os.listdir(DATA_DIR)
        if os.path.isdir(os.path.join(DATA_DIR, d))
    ]
)

print("Total classes:", len(class_names))
model = models.resnet18(weights=None)
model.fc = nn.Linear(model.fc.in_features, 38)

model.load_state_dict(torch.load(MODEL_PATH, map_location="cpu"))

model.eval()

print("Model loaded successfully!")
IMAGE_PATH = sys.argv[1]

image = Image.open(IMAGE_PATH).convert("RGB")
image = transform(image)
image = image.unsqueeze(0)

with torch.no_grad():
    output = model(image)

probabilities = torch.softmax(output, dim=1)
confidence, predicted_class = torch.max(probabilities, dim=1)

predicted_class = predicted_class.item()
confidence = confidence.item() * 100
disease = class_names[predicted_class]

print("Predicted disease:", disease)

print("Confidence:",round(confidence,2),"%")