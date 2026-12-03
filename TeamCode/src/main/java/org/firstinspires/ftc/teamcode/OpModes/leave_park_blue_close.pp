{
  "version": "2.0.0",
  "timestamp": "2026-12-03T16:35:00.000Z",
  "startPoint": {
    "x": 86,
    "y": 133,
    "name": "Blue Close",
    "locked": false,
    "headingDeg": -90
  },
  "lines": [
    {
      "id": "line-blue-close",
      "color": "#4e79a7",
      "name": "Leave and Park",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 135,
        "y": 49
      },
      "controlPoints": [
        {
          "x": 126,
          "y": 109
        }
      ],
      "heading": {
        "type": "constant",
        "reverse": false,
        "startDeg": -90,
        "endDeg": -90
      }
    }
  ],
  "shapes": [],
  "sequence": [
    {
      "kind": "path",
      "lineId": "line-blue-close"
    }
  ],
  "fieldPoints": [],
  "robot": {
    "forwardVelocity": 75,
    "strafeVelocity": 65,
    "aVelocity": 3.141592653589793,
    "kFriction": 0.1,
    "rLength": 17.1735,
    "rWidth": 16.85
  }
}
