{
  "version": "2.0.0",
  "timestamp": "2026-12-03T16:35:00.000Z",
  "startPoint": {
    "x": 55.4,
    "y": 8.5,
    "name": "Red Close",
    "locked": false,
    "headingDeg": 90
  },
  "lines": [
    {
      "id": "line-red-close",
      "color": "#f28e2b",
      "name": "Leave and Park",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 9,
        "y": 95
      },
      "controlPoints": [
        {
          "x": 18,
          "y": 35
        }
      ],
      "heading": {
        "type": "constant",
        "reverse": false,
        "startDeg": 90,
        "endDeg": 90
      }
    }
  ],
  "shapes": [],
  "sequence": [
    {
      "kind": "path",
      "lineId": "line-red-close"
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
